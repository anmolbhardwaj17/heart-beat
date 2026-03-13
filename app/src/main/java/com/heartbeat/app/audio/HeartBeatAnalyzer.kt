package com.heartbeat.app.audio

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Heart beat analyzer using autocorrelation with stability enforcement.
 *
 * Flow:
 * 1. Collect rolling buffers of both envelope and filtered signal (~4 seconds)
 * 2. Run autocorrelation on envelope every ~300ms to find dominant period
 * 3. Candidate BPM must pass stability checks (multiple readings must agree)
 * 4. Beat template is extracted from the *filtered* signal (not envelope) —
 *    this gives a proper heartbeat waveform shape for display
 */
class HeartBeatAnalyzer {

    // Rolling buffers
    private val envelopeBuffer = FloatArray(AudioConfig.ANALYSIS_WINDOW_SAMPLES)
    private val filteredBuffer = FloatArray(AudioConfig.ANALYSIS_WINDOW_SAMPLES)
    private var bufferWritePos = 0
    private var bufferFilled = false
    private var samplesSinceAnalysis = 0
    private var totalSamples = 0L

    // Results
    var currentBpm: Int = 0
        private set
    var confidence: Float = 0f
        private set
    var beatTemplate: FloatArray = FloatArray(0)
        private set
    var isLocked: Boolean = false
        private set

    // Internal
    private var lockedBpm = 0.0
    private val recentCandidates = mutableListOf<Double>()
    private val maxCandidates = 6
    private val agreementThreshold = 0.12
    private var smoothedConfidence = 0f
    private var lastBestLag = 0

    fun feedData(envelope: FloatArray, filtered: FloatArray): Boolean {
        var analysisRan = false
        val len = minOf(envelope.size, filtered.size)

        for (idx in 0 until len) {
            envelopeBuffer[bufferWritePos] = envelope[idx]
            filteredBuffer[bufferWritePos] = filtered[idx]
            bufferWritePos++
            totalSamples++
            samplesSinceAnalysis++

            if (bufferWritePos >= envelopeBuffer.size) {
                bufferWritePos = 0
                bufferFilled = true
            }

            if (bufferFilled &&
                totalSamples > AudioConfig.WARMUP_SAMPLES &&
                samplesSinceAnalysis >= AudioConfig.ANALYSIS_INTERVAL_SAMPLES) {
                samplesSinceAnalysis = 0
                runAnalysis()
                analysisRan = true
            }
        }

        return analysisRan
    }

    private fun runAnalysis() {
        val envData = getLinearBuffer(envelopeBuffer)

        // Normalize envelope
        val mean = envData.average().toFloat()
        for (i in envData.indices) envData[i] = envData[i] - mean
        val energy = envData.sumOf { (it * it).toDouble() }.toFloat()
        if (energy < 1e-10f) {
            smoothedConfidence = smoothedConfidence * 0.8f
            confidence = smoothedConfidence
            return
        }
        val stdDev = sqrt(energy / envData.size)
        for (i in envData.indices) envData[i] = envData[i] / stdDev

        // Autocorrelation
        val minLag = AudioConfig.MIN_LAG
        val maxLag = AudioConfig.MAX_LAG.coerceAtMost(envData.size / 2)
        if (minLag >= maxLag) return

        var bestLag = minLag
        var bestCorr = -1f
        val n = envData.size

        for (lag in minLag..maxLag) {
            var sum = 0f
            val count = n - lag
            for (i in 0 until count) {
                sum += envData[i] * envData[i + lag]
            }
            val corr = sum / count
            if (corr > bestCorr) {
                bestCorr = corr
                bestLag = lag
            }
        }

        // Subharmonic check: if bestLag might be a 2x multiple of the true period,
        // check if there's a strong peak at half the lag (double the BPM).
        // This prevents octave errors where 120 BPM is reported as 60 BPM.
        val halfLag = bestLag / 2
        if (halfLag >= minLag) {
            val halfCorr = autocorrAt(envData, halfLag)
            // If the half-lag correlation is at least 70% of the best, prefer it —
            // autocorrelation always has a peak at 2x the true period, but the
            // true period peak is usually comparable or stronger when normalized.
            if (halfCorr > bestCorr * 0.70f) {
                bestLag = halfLag
                bestCorr = halfCorr
            }
        }

        // Also check 1/3 lag for triple-octave errors (e.g. 180 BPM read as 60)
        val thirdLag = bestLag / 3
        if (thirdLag >= minLag) {
            val thirdCorr = autocorrAt(envData, thirdLag)
            if (thirdCorr > bestCorr * 0.65f) {
                bestLag = thirdLag
                bestCorr = thirdCorr
            }
        }

        // Parabolic interpolation
        val refinedLag = if (bestLag > minLag && bestLag < maxLag) {
            val cm = autocorrAt(envData, bestLag - 1)
            val cp = autocorrAt(envData, bestLag + 1)
            val denom = 2f * (2f * bestCorr - cm - cp)
            if (denom > 1e-6f) bestLag + (cm - cp) / denom
            else bestLag.toFloat()
        } else bestLag.toFloat()

        val rawBpm = 60.0 * AudioConfig.DOWNSAMPLED_RATE / refinedLag

        smoothedConfidence = 0.4f * bestCorr.coerceIn(0f, 1f) + 0.6f * smoothedConfidence
        confidence = smoothedConfidence

        if (bestCorr < 0.05f || rawBpm < AudioConfig.MIN_BPM || rawBpm > AudioConfig.MAX_BPM) {
            if (recentCandidates.size > 0) recentCandidates.removeAt(0)
            checkStability()
            return
        }

        recentCandidates.add(rawBpm)
        while (recentCandidates.size > maxCandidates) recentCandidates.removeAt(0)

        lastBestLag = bestLag
        checkStability()

        // Extract beat template from FILTERED signal for proper waveform shape
        if (isLocked && bestCorr > 0.08f) {
            val filtData = getLinearBuffer(filteredBuffer)
            extractBeatTemplate(filtData, bestLag)
        }
    }

    private fun checkStability() {
        if (recentCandidates.size < 3) return

        val sorted = recentCandidates.sorted()
        val median = sorted[sorted.size / 2]

        val agreeing = recentCandidates.count { abs(it - median) / median < agreementThreshold }
        val ratio = agreeing.toFloat() / recentCandidates.size

        if (ratio >= 0.6f && recentCandidates.size >= 3) {
            val vals = recentCandidates.filter { abs(it - median) / median < agreementThreshold }
            val newBpm = vals.average()

            if (!isLocked) {
                lockedBpm = newBpm
                currentBpm = lockedBpm.toInt().coerceIn(AudioConfig.MIN_BPM, AudioConfig.MAX_BPM)
                isLocked = true
            } else {
                val dev = abs(newBpm - lockedBpm) / lockedBpm
                if (dev < 0.20) {
                    lockedBpm = 0.15 * newBpm + 0.85 * lockedBpm
                    currentBpm = lockedBpm.toInt().coerceIn(AudioConfig.MIN_BPM, AudioConfig.MAX_BPM)
                } else if (dev < 0.35 && ratio > 0.8f && recentCandidates.size >= 5) {
                    lockedBpm = 0.10 * newBpm + 0.90 * lockedBpm
                    currentBpm = lockedBpm.toInt().coerceIn(AudioConfig.MIN_BPM, AudioConfig.MAX_BPM)
                }
            }
        } else if (isLocked && ratio < 0.3f && recentCandidates.size >= maxCandidates) {
            isLocked = false
            currentBpm = 0
            recentCandidates.clear()
        }
    }

    private fun autocorrAt(data: FloatArray, lag: Int): Float {
        val count = data.size - lag
        var sum = 0f
        for (i in 0 until count) sum += data[i] * data[i + lag]
        return sum / count
    }

    private fun extractBeatTemplate(filteredData: FloatArray, lag: Int) {
        val numBeats = (filteredData.size / lag) - 1
        if (numBeats < 2) return

        val template = FloatArray(lag)
        var count = 0

        for (b in 0 until numBeats) {
            val offset = b * lag
            if (offset + lag <= filteredData.size) {
                for (i in 0 until lag) {
                    template[i] = template[i] + filteredData[offset + i]
                }
                count++
            }
        }

        if (count > 0) {
            for (i in template.indices) template[i] = template[i] / count
            beatTemplate = resample(template, AudioConfig.BEAT_TEMPLATE_POINTS)
        }
    }

    private fun resample(input: FloatArray, outputSize: Int): FloatArray {
        if (input.isEmpty()) return FloatArray(outputSize)
        val output = FloatArray(outputSize)
        val ratio = (input.size - 1).toFloat() / (outputSize - 1).toFloat()
        for (i in 0 until outputSize) {
            val srcIdx = i * ratio
            val lo = srcIdx.toInt().coerceAtMost(input.size - 2)
            val frac = srcIdx - lo
            output[i] = input[lo] * (1f - frac) + input[lo + 1] * frac
        }
        return output
    }

    private fun getLinearBuffer(buffer: FloatArray): FloatArray {
        val data = FloatArray(buffer.size)
        if (bufferFilled) {
            val firstLen = buffer.size - bufferWritePos
            System.arraycopy(buffer, bufferWritePos, data, 0, firstLen)
            System.arraycopy(buffer, 0, data, firstLen, bufferWritePos)
        } else {
            System.arraycopy(buffer, 0, data, 0, bufferWritePos)
        }
        return data
    }

    fun reset() {
        envelopeBuffer.fill(0f)
        filteredBuffer.fill(0f)
        bufferWritePos = 0
        bufferFilled = false
        samplesSinceAnalysis = 0
        totalSamples = 0L
        currentBpm = 0
        confidence = 0f
        smoothedConfidence = 0f
        lockedBpm = 0.0
        isLocked = false
        lastBestLag = 0
        recentCandidates.clear()
        beatTemplate = FloatArray(0)
    }
}
