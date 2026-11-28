package com.example.tunningapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tunningapp.R
import com.example.tunningapp.ui.theme.AppTheme
import com.example.tunningapp.ui.theme.colorScheme

/** Color palette picker; each entry shows its background and accent colors. */
@Composable
fun ThemeSelector(current: AppTheme, onSelect: (AppTheme) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        TextButton(onClick = { open = true }) { Text("🎨 " + stringResource(R.string.colors)) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            AppTheme.entries.forEach { theme ->
                val scheme = theme.colorScheme()
                DropdownMenuItem(
                    text = { Text(theme.label + if (theme == current) "  ✓" else "") },
                    leadingIcon = {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Swatch(scheme.background)
                            Swatch(scheme.primary)
                        }
                    },
                    onClick = { onSelect(theme); open = false },
                )
            }
        }
    }
}

@Composable
private fun Swatch(color: Color) {
    Box(
        Modifier.size(18.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .background(color, CircleShape)
    )
}
