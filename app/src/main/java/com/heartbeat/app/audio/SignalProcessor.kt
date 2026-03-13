package com.heartbeat.app.audio

/**
 * Processes raw PCM audio to extract heart sound signals.
 *
 * Pipeline:
 * 1. Anti-alias and downsample 44100 -> 4410 Hz
 * 2. Bandpass filter 15-120 Hz to isolate heart sounds
 * 3. Output both filtered signal and rectified envelope
 */
class SignalProcessor {

    private val bandpass = ButterworthBandpass(
        sampleRate = AudioConfig.DOWNSAMPLED_RATE,
        lowCutoff = 15.0,
        highCutoff = 120.0,
        order = 1
    )

    private val envelopeSmoother = LowPassSmooth(
        sampleRate = AudioConfig.DOWNSAMPLED_RATE,
        cutoffHz = 8.0  // light smoothing, autocorrelation handles the rest
    )

    private val antiAlias = LowPassSmooth(
        sampleRate = AudioConfig.SAMPLE_RATE,
        cutoffHz = (AudioConfig.DOWNSAMPLED_RATE / 2).toDouble()
    )

    data class ProcessedChunk(
        val filtered: FloatArray,
        val envelope: FloatArray
    )

    fun process(rawSamples: ShortArray): ProcessedChunk {
        val downsampledSize = rawSamples.size / AudioConfig.DOWNSAMPLE_FACTOR
        val filtered = FloatArray(downsampledSize)
        val envelope = FloatArray(downsampledSize)

        var outIdx = 0
        for (i in rawSamples.indices) {
            val normalized = rawSamples[i].toDouble() / Short.MAX_VALUE
            val antiAliased = antiAlias.process(normalized)

            if (i % AudioConfig.DOWNSAMPLE_FACTOR == 0 && outIdx < downsampledSize) {
                val filt = bandpass.process(antiAliased)
                filtered[outIdx] = filt.toFloat()

                val rectified = kotlin.math.abs(filt)
                val smoothed = envelopeSmoother.process(rectified)
                envelope[outIdx] = smoothed.toFloat()
                outIdx++
            }
        }

        return ProcessedChunk(filtered, envelope)
    }

    fun reset() {
        bandpass.reset()
        envelopeSmoother.reset()
        antiAlias.reset()
    }
}
