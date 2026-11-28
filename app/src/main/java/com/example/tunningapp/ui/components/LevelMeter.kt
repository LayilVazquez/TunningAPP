package com.example.tunningapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.tunningapp.R
import com.example.tunningapp.ui.theme.InTuneGreen
import kotlin.math.log10

private const val FLOOR_DB = -60f
private const val CLIP_DB = -1f

/** RMS level in dBFS (0 = full scale), floored at [FLOOR_DB]. */
fun levelDb(rms: Float): Float = if (rms <= 0f) FLOOR_DB else (20 * log10(rms)).coerceAtLeast(FLOOR_DB)

/** Horizontal input-level bar: green while a pitch is detected, red when the input clips. */
@Composable
fun LevelMeter(rms: Float, hasPitch: Boolean, modifier: Modifier = Modifier) {
    val db = levelDb(rms)
    val progress by animateFloatAsState(1f - db / FLOOR_DB, label = "level")
    val clipping = db >= CLIP_DB
    val color = when {
        clipping -> MaterialTheme.colorScheme.error
        hasPitch -> InTuneGreen
        else -> MaterialTheme.colorScheme.outline
    }
    val label = stringResource(if (clipping) R.string.level_clipping else R.string.level, db)
    Row(
        modifier.semantics(mergeDescendants = true) { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.weight(1f).height(8.dp),
            drawStopIndicator = {},
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = if (clipping) color else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp),
        )
    }
}
