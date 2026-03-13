package com.heartbeat.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.heartbeat.app.audio.AudioCaptureService
import com.heartbeat.app.audio.AudioConfig
import com.heartbeat.app.audio.HeartBeatAnalyzer
import com.heartbeat.app.audio.SignalProcessor
import com.heartbeat.app.data.HeartBeatHistoryStore
import com.heartbeat.app.data.HeartBeatRecord
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SignalQuality { NO_SIGNAL, WEAK, GOOD }
enum class RecordingState { IDLE, WARMING_UP, RECORDING, FINISHING, COMPLETED, NO_PERMISSION }

data class HeartBeatInfo(
    val bpm: Int = 0,
    val confidence: Float = 0f,
    val status: String = ""
)

class HeartBeatViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val SESSION_DURATION_MS = 30_000L // 30 seconds
    }

    private val audioCaptureService = AudioCaptureService()
    private val signalProcessor = SignalProcessor()
    private val analyzer = HeartBeatAnalyzer()
    private val historyStore = HeartBeatHistoryStore(application)

    private val _heartBeatInfo = MutableStateFlow(HeartBeatInfo())
    val heartBeatInfo: StateFlow<HeartBeatInfo> = _heartBeatInfo.asStateFlow()

    private val _waveformData = MutableStateFlow(listOf<Float>())
    val waveformData: StateFlow<List<Float>> = _waveformData.asStateFlow()

    private val _recordingState = MutableStateFlow(RecordingState.IDLE)
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()

    private val _signalQuality = MutableStateFlow(SignalQuality.NO_SIGNAL)
    val signalQuality: StateFlow<SignalQuality> = _signalQuality.asStateFlow()

    private val _history = MutableStateFlow(listOf<HeartBeatRecord>())
    val history: StateFlow<List<HeartBeatRecord>> = _history.asStateFlow()

    // Countdown timer (seconds remaining)
    private val _timeRemaining = MutableStateFlow(0)
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()

    // Last completed session for results screen
    private val _lastSessionRecord = MutableStateFlow<HeartBeatRecord?>(null)
    val lastSessionRecord: StateFlow<HeartBeatRecord?> = _lastSessionRecord.asStateFlow()

    private var captureJob: Job? = null
    private var timerJob: Job? = null
    private var totalSamples = 0L
    private val rawWaveformBuffer = ArrayDeque<Float>(AudioConfig.BEAT_TEMPLATE_POINTS)

    // Session tracking
    private var sessionStartTime = 0L
    private val sessionBpmReadings = mutableListOf<Int>()
    private var sessionPeakBpm = 0
    private var sessionMinBpm = Int.MAX_VALUE
    private var sessionLastConfidence = 0f
    private var sessionLastZone = ""

    init {
        _history.value = historyStore.loadAll()
    }

    fun startRecording() {
        if (_recordingState.value == RecordingState.RECORDING ||
            _recordingState.value == RecordingState.WARMING_UP) return

        if (!audioCaptureService.initialize()) {
            _recordingState.value = RecordingState.NO_PERMISSION
            return
        }

        signalProcessor.reset()
        analyzer.reset()
        rawWaveformBuffer.clear()
        totalSamples = 0L
        _heartBeatInfo.value = HeartBeatInfo()
        _waveformData.value = emptyList()
        _signalQuality.value = SignalQuality.NO_SIGNAL

        sessionStartTime = System.currentTimeMillis()
        sessionBpmReadings.clear()
        sessionPeakBpm = 0
        sessionMinBpm = Int.MAX_VALUE
        sessionLastConfidence = 0f
        sessionLastZone = ""

        _timeRemaining.value = (SESSION_DURATION_MS / 1000).toInt()
        _recordingState.value = RecordingState.WARMING_UP

        // Start countdown timer
        timerJob = viewModelScope.launch {
            val endTime = System.currentTimeMillis() + SESSION_DURATION_MS
            while (System.currentTimeMillis() < endTime) {
                val remaining = ((endTime - System.currentTimeMillis()) / 1000).toInt().coerceAtLeast(0)
                _timeRemaining.value = remaining
                delay(200)
            }
            _timeRemaining.value = 0
            finishRecording()
        }

        captureJob = viewModelScope.launch {
            launch { audioCaptureService.startCapture() }

            audioCaptureService.audioFlow.collect { rawSamples ->
                val chunk = signalProcessor.process(rawSamples)
                val analysisRan = analyzer.feedData(chunk.envelope, chunk.filtered)

                totalSamples += chunk.envelope.size

                if (_recordingState.value == RecordingState.WARMING_UP &&
                    totalSamples >= AudioConfig.WARMUP_SAMPLES) {
                    _recordingState.value = RecordingState.RECORDING
                }

                if (analysisRan && _recordingState.value == RecordingState.RECORDING) {
                    val conf = analyzer.confidence
                    val locked = analyzer.isLocked

                    val bpm = if (locked) analyzer.currentBpm else 0
                    val remaining = _timeRemaining.value
                    val status = when {
                        locked && conf > 0.20f -> "Heartbeat locked \u00B7 ${remaining}s"
                        locked -> "Tracking heartbeat \u00B7 ${remaining}s"
                        conf > 0.06f -> "Detecting pattern\u2026 \u00B7 ${remaining}s"
                        else -> "Searching for heartbeat\u2026 \u00B7 ${remaining}s"
                    }
                    _heartBeatInfo.value = HeartBeatInfo(bpm = bpm, confidence = conf, status = status)

                    _signalQuality.value = when {
                        locked && conf > 0.15f -> SignalQuality.GOOD
                        locked -> SignalQuality.WEAK
                        conf > 0.06f -> SignalQuality.WEAK
                        else -> SignalQuality.NO_SIGNAL
                    }

                    // Track session stats
                    if (bpm > 0) {
                        sessionBpmReadings.add(bpm)
                        if (bpm > sessionPeakBpm) sessionPeakBpm = bpm
                        if (bpm < sessionMinBpm) sessionMinBpm = bpm
                        sessionLastConfidence = conf
                        sessionLastZone = getZoneName(bpm)
                    }

                    if (locked && analyzer.beatTemplate.isNotEmpty()) {
                        _waveformData.value = analyzer.beatTemplate.toList()
                    }
                }

                if (!analyzer.isLocked || analyzer.beatTemplate.isEmpty()) {
                    for (sample in chunk.filtered) {
                        if (rawWaveformBuffer.size >= AudioConfig.BEAT_TEMPLATE_POINTS) {
                            rawWaveformBuffer.removeFirst()
                        }
                        rawWaveformBuffer.addLast(sample)
                    }
                    _waveformData.value = rawWaveformBuffer.toList()
                }
            }
        }
    }

    private fun finishRecording() {
        captureJob?.cancel()
        captureJob = null
        audioCaptureService.stopCapture()

        // Save to history if we got valid readings
        if (sessionBpmReadings.isNotEmpty()) {
            val avgBpm = sessionBpmReadings.average().toInt()
            val duration = ((System.currentTimeMillis() - sessionStartTime) / 1000).toInt()
            val record = HeartBeatRecord(
                bpm = avgBpm,
                minBpm = sessionMinBpm,
                maxBpm = sessionPeakBpm,
                avgBpm = avgBpm,
                confidence = sessionLastConfidence,
                zone = getZoneName(avgBpm),
                durationSeconds = duration,
                readingCount = sessionBpmReadings.size
            )
            historyStore.save(record)
            _history.value = historyStore.loadAll()
            _lastSessionRecord.value = record
            _recordingState.value = RecordingState.COMPLETED
        } else {
            _recordingState.value = RecordingState.IDLE
        }

        _heartBeatInfo.value = HeartBeatInfo()
        _waveformData.value = emptyList()
        _signalQuality.value = SignalQuality.NO_SIGNAL
        _timeRemaining.value = 0
    }

    fun stopRecording() {
        timerJob?.cancel()
        timerJob = null
        finishRecording()
    }

    fun dismissResults() {
        _recordingState.value = RecordingState.IDLE
        _lastSessionRecord.value = null
    }

    fun deleteRecord(index: Int) {
        historyStore.deleteAt(index)
        _history.value = historyStore.loadAll()
    }

    fun clearHistory() {
        historyStore.clear()
        _history.value = emptyList()
    }

    fun onPermissionDenied() {
        _recordingState.value = RecordingState.NO_PERMISSION
    }

    override fun onCleared() {
        super.onCleared()
        audioCaptureService.release()
    }

    private fun getZoneName(bpm: Int): String = when {
        bpm < 60 -> "Resting"
        bpm < 80 -> "Normal"
        bpm < 100 -> "Elevated"
        bpm < 140 -> "Active"
        else -> "Intense"
    }
}
