package com.example.tunningapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.tunningapp.dsp.Accent
import com.example.tunningapp.dsp.accentOf
import com.example.tunningapp.model.Meter
import com.example.tunningapp.model.Subdivision
import com.example.tunningapp.ui.theme.LocalNeonGlow
import com.example.tunningapp.ui.theme.glowCircle
import com.example.tunningapp.ui.theme.glowLine

/**
 * One bar, left to right: a tick per click (tall on beats) and a ball that sweeps across in time,
 * pulsing on every click. [progress] (0..1 through the bar) is read at draw time, so only the canvas redraws.
 */
@Composable
fun BeatBar(meter: Meter, sub: Subdivision, progress: () -> Float, modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val idle = MaterialTheme.colorScheme.outline
    val glow = LocalNeonGlow.current
    val pulsesPerBar = meter.pulsesPerBar(sub) ?: return

    Canvas(modifier.height(96.dp)) {
        val pad = 16.dp.toPx()
        val width = size.width - 2 * pad
        val mid = size.height / 2
        val stroke = 3.dp.toPx()
        val p = progress()
        fun x(fraction: Float) = pad + width * fraction

        drawLine(idle.copy(alpha = 0.4f), Offset(x(0f), mid), Offset(x(1f), mid), stroke, StrokeCap.Round)
        for (i in 0 until pulsesPerBar) {
            val f = i.toFloat() / pulsesPerBar
            val h = size.height * when (accentOf(i.toLong(), meter, sub)) {
                Accent.BAR -> 0.4f
                Accent.BEAT -> 0.3f
                Accent.SUB -> 0.15f
            }
            val lit = f <= p // ticks light up once the ball passes them
            val color = if (lit) accent else idle
            val top = Offset(x(f), mid - h)
            val bottom = Offset(x(f), mid + h)
            if (glow && lit) glowLine(color, top, bottom, stroke)
            drawLine(color, top, bottom, stroke, StrokeCap.Round)
        }

        val sincePulse = (p * pulsesPerBar) % 1f // 0 right on a click
        val flash = (1 - sincePulse).let { it * it * it * it }
        val radius = 10.dp.toPx() * (1 + 0.6f * flash)
        val ball = Offset(x(p), mid)
        if (glow) glowCircle(accent, radius, ball)
        drawCircle(accent, radius, ball)
    }
}
