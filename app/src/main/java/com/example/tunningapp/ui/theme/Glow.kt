package com.example.tunningapp.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope

/** True while the Neon palette is active: canvases add a soft halo to their highlights. */
val LocalNeonGlow = staticCompositionLocalOf { false }

private val HALO = floatArrayOf(4f, 2.5f, 1.6f) // halo widths, as multiples of the stroke/radius

/** Neon halo: wide, faint copies of the line drawn under it. */
fun DrawScope.glowLine(color: Color, start: Offset, end: Offset, width: Float) {
    for (k in HALO) drawLine(color.copy(alpha = 0.15f), start, end, width * k, StrokeCap.Round)
}

fun DrawScope.glowCircle(color: Color, radius: Float, center: Offset) {
    for (k in HALO) drawCircle(color.copy(alpha = 0.15f), radius * k, center)
}
