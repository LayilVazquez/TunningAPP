package com.example.tunningapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tunningapp.model.Pitch

/**
 * One button per string, low to high. Locked string = filled, auto-detected string = tonal.
 * Tapping a string locks it (manual mode); tapping the locked string returns to auto.
 */
@Composable
fun StringSelector(
    strings: List<Int>,
    activeIndex: Int?,
    lockedIndex: Int?,
    onToggleLock: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        strings.forEachIndexed { i, midi ->
            val m = Modifier.weight(1f)
            val pad = PaddingValues(0.dp)
            val click = { onToggleLock(i) }
            val label = @Composable { Text(Pitch.name(midi)) }
            when (i) {
                lockedIndex -> Button(click, m, contentPadding = pad) { label() }
                activeIndex -> FilledTonalButton(click, m, contentPadding = pad) { label() }
                else -> OutlinedButton(click, m, contentPadding = pad) { label() }
            }
        }
    }
}
