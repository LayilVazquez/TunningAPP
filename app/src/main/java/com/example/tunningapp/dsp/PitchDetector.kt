package com.example.tunningapp.dsp

import kotlin.math.sqrt

/**
 * YIN fundamental-frequency estimator (de Cheveigné & Kawahara, 2002).
 *
 * The lowest detectable frequency is sampleRate / (bufferSize / 2):
 * 44100 Hz with a 4096-sample buffer gives ~21.5 Hz, enough for a 5-string bass low B (30.87 Hz).
 */
class PitchDetector(
    private val sampleRate: Int,
    bufferSize: Int,
    private val threshold: Float = 0.15f,
    private val minRms: Float = 0.005f,
) {
    private val half = bufferSize / 2
    private val yin = FloatArray(half)

    /** Returns the fundamental frequency in Hz, or null when the input is silent or has no clear pitch. */
    fun detect(buffer: FloatArray): Float? {
        require(buffer.size >= half * 2) { "buffer must hold at least ${half * 2} samples" }
        if (rms(buffer) < minRms) return null

        // Cumulative mean normalized difference function.
        yin[0] = 1f
        var runningSum = 0f
        for (tau in 1 until half) {
            var sum = 0f
            for (i in 0 until half) {
                val d = buffer[i] - buffer[i + tau]
                sum += d * d
            }
            runningSum += sum
            yin[tau] = if (runningSum == 0f) 1f else sum * tau / runningSum
        }

        // First dip under the threshold, then walk down to its local minimum.
        var tau = 2
        while (tau < half) {
            if (yin[tau] < threshold) {
                while (tau + 1 < half && yin[tau + 1] < yin[tau]) tau++
                return sampleRate / refine(tau)
            }
            tau++
        }
        return null
    }

    /** Parabolic interpolation around the minimum for sub-sample precision. */
    private fun refine(tau: Int): Float {
        if (tau + 1 >= half) return tau.toFloat()
        val s0 = yin[tau - 1]
        val s1 = yin[tau]
        val s2 = yin[tau + 1]
        val denom = s0 - 2 * s1 + s2
        return if (denom == 0f) tau.toFloat() else tau + (s0 - s2) / (2 * denom)
    }
}

/** Root-mean-square level of [buffer]; 1.0 is digital full scale. */
fun rms(buffer: FloatArray): Float {
    var sum = 0f
    for (s in buffer) sum += s * s
    return sqrt(sum / buffer.size)
}
