package com.heartbeat.app.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

class AudioCaptureService {

    private var audioRecord: AudioRecord? = null
    private val _audioFlow = MutableSharedFlow<ShortArray>(extraBufferCapacity = 10)
    val audioFlow: SharedFlow<ShortArray> = _audioFlow

    val bufferSize: Int by lazy {
        val minSize = AudioRecord.getMinBufferSize(
            AudioConfig.SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        maxOf(minSize * 4, AudioConfig.BUFFER_SIZE_SAMPLES * 4 * 2)
    }

    @SuppressLint("MissingPermission")
    fun initialize(): Boolean {
        // Try audio sources in order of preference for heart sound capture:
        // 1. UNPROCESSED (API 29+): raw signal, no AGC/noise suppression
        // 2. VOICE_RECOGNITION: minimal processing, widely supported
        // 3. MIC: fallback, may have AGC but always works
        val sources = mutableListOf<Int>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            sources.add(MediaRecorder.AudioSource.UNPROCESSED)
        }
        sources.add(MediaRecorder.AudioSource.VOICE_RECOGNITION)
        sources.add(MediaRecorder.AudioSource.MIC)

        for (source in sources) {
            try {
                audioRecord = AudioRecord(
                    source,
                    AudioConfig.SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
                )
                if (audioRecord?.state == AudioRecord.STATE_INITIALIZED) {
                    return true
                }
                audioRecord?.release()
            } catch (_: Exception) {
                audioRecord?.release()
            }
        }

        audioRecord = null
        return false
    }

    suspend fun startCapture() = withContext(Dispatchers.Default) {
        val record = audioRecord ?: return@withContext
        record.startRecording()

        val buffer = ShortArray(AudioConfig.BUFFER_SIZE_SAMPLES)

        while (isActive) {
            val read = record.read(buffer, 0, buffer.size)
            if (read > 0) {
                _audioFlow.emit(buffer.copyOf(read))
            }
        }
    }

    fun stopCapture() {
        try {
            audioRecord?.stop()
        } catch (_: Exception) { }
    }

    fun release() {
        stopCapture()
        audioRecord?.release()
        audioRecord = null
    }
}
