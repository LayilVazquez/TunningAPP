package com.example.tunningapp.ui.components

import android.media.AudioDeviceInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tunningapp.R
import com.example.tunningapp.audio.label

/** Picks the microphone: automatic (system default) or a connected wired / USB / Bluetooth input. */
@Composable
fun InputSelector(
    devices: List<AudioDeviceInfo>,
    selected: AudioDeviceInfo?,
    onSelect: (AudioDeviceInfo?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    val auto = stringResource(R.string.input_auto)
    Box(modifier) {
        TextButton(onClick = { open = true }) { Text("🎤 " + (selected?.label() ?: auto)) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text(auto) }, onClick = { onSelect(null); open = false })
            devices.forEach { device ->
                DropdownMenuItem(text = { Text(device.label()) }, onClick = { onSelect(device); open = false })
            }
            if (devices.isEmpty()) {
                DropdownMenuItem(text = { Text(stringResource(R.string.input_none)) }, onClick = {}, enabled = false)
            }
        }
    }
}
