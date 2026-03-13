package com.heartbeat.app.audio

import kotlin.math.*

/**
 * Second-order IIR biquad section.
 */
class BiquadSection(
    private val b0: Double,
    private val b1: Double,
    private val b2: Double,
    private val a1: Double,
    private val a2: Double
) {
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    fun process(input: Double): Double {
        val output = b0 * input + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = input
        y2 = y1
        y1 = output
        return output
    }

    fun reset() {
        x1 = 0.0; x2 = 0.0; y1 = 0.0; y2 = 0.0
    }
}

/**
 * Butterworth bandpass filter implemented as cascaded biquad sections.
 * Uses bilinear transform for analog-to-digital conversion.
 */
class ButterworthBandpass(
    private val sampleRate: Int,
    private val lowCutoff: Double,
    private val highCutoff: Double,
    private val order: Int = 2
) {
    private val sections: List<BiquadSection>

    init {
        sections = designBandpass()
    }

    private fun designBandpass(): List<BiquadSection> {
        // For a bandpass, we cascade a high-pass and a low-pass
        val hpSections = designHighPass(lowCutoff, order)
        val lpSections = designLowPass(highCutoff, order)
        return hpSections + lpSections
    }

    private fun designLowPass(cutoff: Double, n: Int): List<BiquadSection> {
        val sections = mutableListOf<BiquadSection>()
        val wc = tan(PI * cutoff / sampleRate)

        for (i in 0 until n) {
            val theta = PI * (2 * i + 1) / (2 * n)
            val alpha = -cos(theta)

            val a0 = 1.0 + wc * wc - 2.0 * wc * cos(theta + PI / 2)
            val k = wc * wc

            // Bilinear transform coefficients for 2nd order LP section
            val realPole = wc * cos(theta + PI / 2)
            val imagPole = wc * sin(theta + PI / 2)

            // Direct form biquad from analog prototype via bilinear transform
            val wc2 = wc * wc
            val cosTheta = cos(PI / 2 + theta)
            val denom = 1.0 + 2.0 * wc * (-cosTheta) + wc2

            val b0 = wc2 / denom
            val b1 = 2.0 * wc2 / denom
            val b2 = wc2 / denom
            val a1 = 2.0 * (wc2 - 1.0) / denom
            val a2 = (1.0 - 2.0 * wc * (-cosTheta) + wc2) / denom

            sections.add(BiquadSection(b0, b1, b2, a1, a2))
        }
        return sections
    }

    private fun designHighPass(cutoff: Double, n: Int): List<BiquadSection> {
        val sections = mutableListOf<BiquadSection>()
        val wc = tan(PI * cutoff / sampleRate)

        for (i in 0 until n) {
            val theta = PI * (2 * i + 1) / (2 * n)
            val cosTheta = cos(PI / 2 + theta)
            val wc2 = wc * wc
            val denom = 1.0 + 2.0 * wc * (-cosTheta) + wc2

            val b0 = 1.0 / denom
            val b1 = -2.0 / denom
            val b2 = 1.0 / denom
            val a1 = 2.0 * (wc2 - 1.0) / denom
            val a2 = (1.0 - 2.0 * wc * (-cosTheta) + wc2) / denom

            sections.add(BiquadSection(b0, b1, b2, a1, a2))
        }
        return sections
    }

    fun process(input: Double): Double {
        var value = input
        for (section in sections) {
            value = section.process(value)
        }
        return value
    }

    fun reset() {
        sections.forEach { it.reset() }
    }
}

/**
 * Simple single-pole low-pass filter for envelope smoothing.
 */
class LowPassSmooth(sampleRate: Int, cutoffHz: Double) {
    private val alpha: Double
    private var lastOutput = 0.0

    init {
        val rc = 1.0 / (2.0 * PI * cutoffHz)
        val dt = 1.0 / sampleRate
        alpha = dt / (rc + dt)
    }

    fun process(input: Double): Double {
        lastOutput = alpha * input + (1.0 - alpha) * lastOutput
        return lastOutput
    }

    fun reset() {
        lastOutput = 0.0
    }
}
