package com.example.tunningapp.dsp

import com.example.tunningapp.model.Meter
import com.example.tunningapp.model.Subdivision
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val CLICK_SECONDS = 0.03

/** Click strength: bar downbeat, quarter-note beat, or subdivision in between. */
enum class Accent(val frequency: Double, val gain: Float) {
    BAR(1760.0, 1f),
    BEAT(1320.0, 0.7f),
    SUB(990.0, 0.4f),
}

/** Samples between clicks. Kept fractional so long runs don't drift from the BPM. */
fun pulseLength(bpm: Int, meter: Meter, sub: Subdivision, rate: Int): Double =
    rate * 60.0 * meter.unit / (bpm * sub.perWhole)

fun accentOf(pulse: Long, meter: Meter, sub: Subdivision): Accent {
    val inBar = (pulse % checkNotNull(meter.pulsesPerBar(sub)) { "$sub doesn't fit ${meter.label}" }).toInt()
    val perBeat = sub.perWhole / meter.unit // 0 when the click is longer than a beat: every click is a beat
    return when {
        inBar == 0 -> Accent.BAR
        perBeat == 0 || inBar % perBeat == 0 -> Accent.BEAT
        else -> Accent.SUB
    }
}

/** Fills [out] with the click track from absolute sample [startFrame]: short decaying sine blips, silence between. */
fun renderClicks(out: FloatArray, startFrame: Long, bpm: Int, meter: Meter, sub: Subdivision, rate: Int) {
    val period = pulseLength(bpm, meter, sub, rate)
    val clickLen = (rate * CLICK_SECONDS).toInt()
    for (i in out.indices) {
        val n = startFrame + i
        val pulse = (n / period).toLong()
        val offset = n - (pulse * period).toLong()
        out[i] = if (offset < clickLen) {
            val accent = accentOf(pulse, meter, sub)
            accent.gain * (sin(2 * PI * accent.frequency * offset / rate) * exp(-5.0 * offset / clickLen)).toFloat()
        } else 0f
    }
}
