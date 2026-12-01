package com.example.tunningapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.tunningapp.R
import com.example.tunningapp.audio.MetronomePlayer
import com.example.tunningapp.audio.OUT_RATE
import com.example.tunningapp.dsp.pulseLength
import com.example.tunningapp.model.Meter
import com.example.tunningapp.model.Subdivision
import com.example.tunningapp.ui.components.BeatBar
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val BPM_RANGE = 30..300

/** Metronome tab: BPM, time signature, note value and a bar animation driven by the audio clock. Uses no microphone. */
@Composable
fun MetronomeScreen(modifier: Modifier = Modifier) {
    var bpm by rememberSaveable { mutableIntStateOf(100) }
    var dragBpm by remember { mutableStateOf<Float?>(null) } // playback restarts only when the slider is released
    var typedBpm by remember { mutableStateOf<String?>(null) } // applied on Done/Enter or when the field loses focus
    var meter by rememberSaveable { mutableStateOf(Meter.FOUR_FOUR) }
    var sub by rememberSaveable { mutableStateOf(Subdivision.QUARTER) }
    var playing by rememberSaveable { mutableStateOf(false) }

    val player = remember { MetronomePlayer() }
    var progress by remember { mutableFloatStateOf(0f) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(playing, bpm, meter, sub) {
        progress = 0f
        if (!playing) return@LaunchedEffect
        // Stops while the app is in the background, like the reference tone.
        launch { lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { player.play(bpm, meter, sub) } }
        val barFrames = pulseLength(bpm, meter, sub, OUT_RATE) * checkNotNull(meter.pulsesPerBar(sub))
        while (true) withFrameNanos {
            progress = player.playedFrames()?.let { (it % barFrames / barFrames).toFloat() } ?: 0f
        }
    }

    val view = LocalView.current
    DisposableEffect(view, playing) {
        view.keepScreenOn = playing
        onDispose { view.keepScreenOn = false }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val focusManager = LocalFocusManager.current
        BasicTextField(
            value = typedBpm ?: "${dragBpm?.roundToInt() ?: bpm}",
            onValueChange = { typedBpm = it.filter(Char::isDigit).take(3) },
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth().onFocusChanged { focus ->
                if (!focus.isFocused) {
                    typedBpm?.toIntOrNull()?.let { bpm = it.coerceIn(BPM_RANGE) }
                    typedBpm = null
                }
            },
        )
        Text(stringResource(R.string.bpm, meter.unit), style = MaterialTheme.typography.titleMedium)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { bpm = (bpm - 1).coerceIn(BPM_RANGE) }) { Text("−") }
            Slider(
                value = dragBpm ?: bpm.toFloat(),
                onValueChange = { dragBpm = it },
                onValueChangeFinished = { dragBpm?.let { bpm = it.roundToInt() }; dragBpm = null },
                valueRange = BPM_RANGE.first.toFloat()..BPM_RANGE.last.toFloat(),
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(onClick = { bpm = (bpm + 1).coerceIn(BPM_RANGE) }) { Text("+") }
        }

        BeatBar(meter, sub, progress = { progress }, modifier = Modifier.fillMaxWidth())

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            Meter.entries.forEach {
                FilterChip(
                    selected = it == meter,
                    onClick = { meter = it; if (it.pulsesPerBar(sub) == null) sub = it.beatNote },
                    label = { Text(it.label) },
                )
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            Subdivision.entries.filter { meter.pulsesPerBar(it) != null }.forEach {
                FilterChip(selected = it == sub, onClick = { sub = it }, label = { Text(it.label) })
            }
        }

        Button(onClick = { playing = !playing }, Modifier.padding(top = 8.dp)) {
            Text(stringResource(if (playing) R.string.stop else R.string.start), fontSize = 20.sp)
        }
    }
}
