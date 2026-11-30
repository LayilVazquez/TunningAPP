package com.example.tunningapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.tunningapp.ui.theme.InTuneGreen
import com.example.tunningapp.ui.theme.LocalNeonGlow
import com.example.tunningapp.ui.theme.glowCircle
import com.example.tunningapp.ui.theme.glowLine
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

const val RANGE_CENTS = 50f
const val IN_TUNE_CENTS = 5f
private const val SWEEP_DEG = 140f

/** Semicircular needle gauge from -50 (flat) to +50 (sharp) cents. */
@Composable
fun TuningGauge(cents: Float, needleColor: Color, description: String, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(cents.coerceIn(-RANGE_CENTS, RANGE_CENTS), label = "needle")
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val inTuneColor = InTuneGreen
    val glow = LocalNeonGlow.current

    Canvas(modifier.aspectRatio(2f).semantics { contentDescription = description }) {
        val radius = min(size.width / 2, size.height) * 0.9f
        val center = Offset(size.width / 2, size.height * 0.95f)
        fun angleFor(c: Float) = Math.toRadians((-90 + c / RANGE_CENTS * SWEEP_DEG / 2).toDouble())
        fun point(c: Float, r: Float) = angleFor(c).let { Offset(center.x + r * cos(it).toFloat(), center.y + r * sin(it).toFloat()) }

        drawArc(
            color = trackColor, startAngle = -90 - SWEEP_DEG / 2, sweepAngle = SWEEP_DEG, useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2),
            style = Stroke(width = radius * 0.04f, cap = StrokeCap.Round),
        )
        // In-tune zone (±IN_TUNE_CENTS).
        drawArc(
            color = inTuneColor, startAngle = -90 - IN_TUNE_CENTS / RANGE_CENTS * SWEEP_DEG / 2,
            sweepAngle = IN_TUNE_CENTS * 2 / RANGE_CENTS * SWEEP_DEG / 2, useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2),
            style = Stroke(width = radius * 0.08f),
        )
        for (c in -50..50 step 10) {
            val long = c % 50 == 0
            drawLine(tickColor, point(c.toFloat(), radius * (if (long) 0.78f else 0.84f)), point(c.toFloat(), radius * 0.92f), strokeWidth = radius * 0.015f)
        }
        if (glow) {
            glowLine(needleColor, center, point(animated, radius * 0.95f), radius * 0.03f)
            glowCircle(needleColor, radius * 0.05f, center)
        }
        drawLine(needleColor, center, point(animated, radius * 0.95f), strokeWidth = radius * 0.03f, cap = StrokeCap.Round)
        drawCircle(needleColor, radius * 0.05f, center)
    }
}
