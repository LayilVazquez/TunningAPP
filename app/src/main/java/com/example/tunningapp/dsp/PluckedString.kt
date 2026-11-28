package com.example.tunningapp.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.abs
import kotlin.random.Random

/**
 * One plucked-string note via Karplus–Strong synthesis: a burst of noise circulating in a
 * delay line one period long, low-passed on every pass, so it sounds like a real picked string.
 * A first-order all-pass adds the fractional part of the period, keeping the pitch exact
 * (an integer-only delay line would be up to ~7 cents off on the high E).
 * The fundamental decays by 60 dB over [ringSeconds]; output is normalised to a peak of 1.
 */
fun pluck(frequency: Double, sampleRate: Int, seconds: Double, ringSeconds: Double = 4.0, seed: Int = 1): FloatArray {
    val period = sampleRate / frequency
    // Averaging a sample with the next one shortens the n-sample loop by 0.5; the all-pass adds back 0.1..1.1.
    val n = floor(period + 0.4).toInt()
    val frac = period + 0.5 - n
    val c = (1 - frac) / (1 + frac)
    // Per-period loss so every string rings about as long; divides out the averaging filter's own loss.
    val loss = (10.0.pow(-3.0 / (frequency * ringSeconds)) / cos(PI * frequency / sampleRate)).coerceAtMost(1.0)

    // Excitation: softened zero-mean noise (a pick, not a hammer).
    val rnd = Random(seed)
    var smooth = 0.0
    val line = DoubleArray(n) { smooth += 0.5 * (rnd.nextDouble(-1.0, 1.0) - smooth); smooth }
    val mean = line.average()
    for (i in line.indices) line[i] -= mean

    val out = FloatArray((seconds * sampleRate).toInt())
    var idx = 0
    var apIn = 0.0
    var apOut = 0.0
    for (i in out.indices) {
        val cur = line[idx]
        val next = line[(idx + 1) % n]
        val avg = loss * 0.5 * (cur + next)
        apOut = c * avg + apIn - c * apOut
        apIn = avg
        line[idx] = apOut
        idx = (idx + 1) % n
        out[i] = cur.toFloat()
    }
    val peak = out.maxOf { abs(it) }
    if (peak > 0f) for (i in out.indices) out[i] /= peak
    return out
}
