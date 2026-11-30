package com.example.tunningapp.dsp

import com.example.tunningapp.model.Subdivision
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

const val BEATS_PER_BAR = 4
private const val CLICK_SECONDS = 0.03

/** Click strength: bar downbeat, quarter-note beat, or subdivision in between. */
enum class Accent(val frequency: Double, val gain: Float) {
    BAR(1760.0, 1f),
    BEAT(1320.0, 0.7f),
    SUB(990.0, 0.4f),
}

/** Samples between clicks. Kept fractional so long runs don't drift from the BPM. */
fun pulseLength(bpm: Int, sub: Subdivision, rate: Int): Double =
    rate * 60.0 * BEATS_PER_BAR / (bpm * sub.pulsesPerBar)

fun accentOf(pulse: Long, sub: Subdivision): Accent {
    val inBar = (pulse % sub.pulsesPerBar).toInt()
    val perBeat = sub.pulsesPerBar / BEATS_PER_BAR // 0 for whole and half notes: every click is a beat
    return when {
        inBar == 0 -> Accent.BAR
        perBeat == 0 || inBar % perBeat == 0 -> Accent.BEAT
        else -> Accent.SUB
    }
}

/** Fills [out] with the click track from absolute sample [startFrame]: short decaying sine blips, silence between. */
fun renderClicks(out: FloatArray, startFrame: Long, bpm: Int, sub: Subdivision, rate: Int) {
    val period = pulseLength(bpm, sub, rate)
    val clickLen = (rate * CLICK_SECONDS).toInt()
    for (i in out.indices) {
        val n = startFrame + i
        val pulse = (n / period).toLong()
        val offset = n - (pulse * period).toLong()
        out[i] = if (offset < clickLen) {
            val accent = accentOf(pulse, sub)
            accent.gain * (sin(2 * PI * accent.frequency * offset / rate) * exp(-5.0 * offset / clickLen)).toFloat()
        } else 0f
    }
}
