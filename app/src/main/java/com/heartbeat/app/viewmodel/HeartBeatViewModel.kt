package com.heartbeat.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heartbeat.app.audio.AudioCaptureService
import com.heartbeat.app.audio.AudioConfig
import com.heartbeat.app.audio.HeartBeatAnalyzer
import com.heartbeat.app.audio.SignalProcessor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class SignalQuality { NO_SIGNAL, WEAK, GOOD }
enum class RecordingState { IDLE, WARMING_UP, RECORDING, NO_PERMISSION }

data class HeartBeatInfo(
    val bpm: Int = 0,
    val confidence: Float = 0f,
    val status: String = ""
)

class HeartBeatViewModel : ViewModel() {

    private val audioCaptureService = AudioCaptureService()
    private val signalProcessor = SignalProcessor()
    private val analyzer = HeartBeatAnalyzer()

    private val _heartBeatInfo = MutableStateFlow(HeartBeatInfo())
    val heartBeatInfo: StateFlow<HeartBeatInfo> = _heartBeatInfo.asStateFlow()

    private val _waveformData = MutableStateFlow(listOf<Float>())
    val waveformData: StateFlow<List<Float>> = _waveformData.asStateFlow()

    private val _recordingState = MutableStateFlow(RecordingState.IDLE)
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()

    private val _signalQuality = MutableStateFlow(SignalQuality.NO_SIGNAL)
    val signalQuality: StateFlow<SignalQuality> = _signalQuality.asStateFlow()

    private var captureJob: Job? = null
    private var totalSamples = 0L
    private val rawWaveformBuffer = ArrayDeque<Float>(AudioConfig.BEAT_TEMPLATE_POINTS)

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

        _recordingState.value = RecordingState.WARMING_UP

        captureJob = viewModelScope.launch {
            launch { audioCaptureService.startCapture() }

            audioCaptureService.audioFlow.collect { rawSamples ->
                val chunk = signalProcessor.process(rawSamples)
                // Feed both envelope (for detection) and filtered (for beat template)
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
                    val status = when {
                        locked && conf > 0.20f -> "Heartbeat locked"
                        locked -> "Tracking heartbeat"
                        conf > 0.06f -> "Detecting pattern\u2026"
                        else -> "Searching for heartbeat\u2026"
                    }
                    _heartBeatInfo.value = HeartBeatInfo(bpm = bpm, confidence = conf, status = status)

                    _signalQuality.value = when {
                        locked && conf > 0.15f -> SignalQuality.GOOD
                        locked -> SignalQuality.WEAK
                        conf > 0.06f -> SignalQuality.WEAK
                        else -> SignalQuality.NO_SIGNAL
                    }

                    // Show beat template when locked
                    if (locked && analyzer.beatTemplate.isNotEmpty()) {
                        _waveformData.value = analyzer.beatTemplate.toList()
                    }
                }

                // Raw scrolling waveform while searching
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

    fun stopRecording() {
        captureJob?.cancel()
        captureJob = null
        audioCaptureService.stopCapture()
        _recordingState.value = RecordingState.IDLE
    }

    fun onPermissionDenied() {
        _recordingState.value = RecordingState.NO_PERMISSION
    }

    override fun onCleared() {
        super.onCleared()
        audioCaptureService.release()
    }
}
