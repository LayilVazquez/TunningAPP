package com.example.tunningapp.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.tunningapp.PREF_NOISE_FILTER
import com.example.tunningapp.R
import com.example.tunningapp.audio.MicReading
import com.example.tunningapp.audio.inputDevicesFlow
import com.example.tunningapp.audio.isBluetooth
import com.example.tunningapp.audio.micPitchFlow
import com.example.tunningapp.audio.playTone
import com.example.tunningapp.model.Pitch
import com.example.tunningapp.model.TUNINGS
import com.example.tunningapp.settings
import com.example.tunningapp.ui.components.IN_TUNE_CENTS
import com.example.tunningapp.ui.components.InputSelector
import com.example.tunningapp.ui.components.LevelMeter
import com.example.tunningapp.ui.components.StringSelector
import com.example.tunningapp.ui.components.ThemeSelector
import com.example.tunningapp.ui.components.TuningGauge
import com.example.tunningapp.ui.components.TuningPicker
import com.example.tunningapp.ui.theme.AppTheme
import com.example.tunningapp.ui.theme.InTuneGreen
import kotlinx.coroutines.flow.catch
import kotlin.math.abs

/** Entry screen: asks for the microphone, then shows the tuner. */
@Composable
fun TunerScreen(theme: AppTheme, onThemeChange: (AppTheme) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) { if (!granted) launcher.launch(Manifest.permission.RECORD_AUDIO) }

    if (granted) {
        Tuner(theme, onThemeChange, modifier)
    } else {
        Column(
            modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.mic_rationale), style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }, Modifier.padding(top = 16.dp)) {
                Text(stringResource(R.string.grant_mic))
            }
        }
    }
}

@Suppress("MissingPermission") // only composed after RECORD_AUDIO is granted
@Composable
private fun Tuner(theme: AppTheme, onThemeChange: (AppTheme) -> Unit, modifier: Modifier = Modifier) {
    var tuningIndex by rememberSaveable { mutableIntStateOf(0) }
    var lockedString by rememberSaveable { mutableStateOf<Int?>(null) }
    var micError by remember { mutableStateOf(false) }
    val tuning = TUNINGS[tuningIndex]

    val context = LocalContext.current
    val devices by remember { inputDevicesFlow(context) }.collectAsStateWithLifecycle(emptyList())
    var inputId by rememberSaveable { mutableStateOf<Int?>(null) }
    val input = devices.firstOrNull { it.id == inputId } // falls back to automatic if it disconnects

    var noiseFilter by remember { mutableStateOf(context.settings().getBoolean(PREF_NOISE_FILTER, false)) }

    // Reference tone plays the locked string; it stops when the string is unlocked or the app leaves the screen.
    var reference by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(lockedString) { if (lockedString == null) reference = false }
    val toneMidi = lockedString?.takeIf { reference }?.let { tuning.strings[it] }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(toneMidi) {
        if (toneMidi != null) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { playTone(Pitch.frequency(toneMidi)) }
    }

    // Collected only while the app is visible, so the mic is released in the background.
    LaunchedEffect(input?.id) { micError = false }
    val pitchFlow = remember(input?.id, noiseFilter) {
        micPitchFlow(context, input, noiseFilter).catch { micError = true; emit(MicReading(null, 0f)) }
    }
    val reading by pitchFlow.collectAsStateWithLifecycle(initialValue = MicReading(null, 0f))
    val pitch = reading.pitch

    // Keep the last detected note on screen between plucks.
    var lastPitch by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(pitch) { pitch?.let { lastPitch = it } }
    val hz = lastPitch?.toDouble()

    val target = lockedString ?: hz?.let { tuning.closestString(it) }
    val targetMidi = target?.let { tuning.strings[it] }
    val cents = if (hz != null && targetMidi != null) Pitch.cents(hz, Pitch.frequency(targetMidi)).toFloat() else 0f
    val inTune = hz != null && abs(cents) <= IN_TUNE_CENTS
    val listening = pitch != null

    // Tuning needs both hands; don't let the screen turn off.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            InputSelector(devices, input, onSelect = { inputId = it?.id }, Modifier.weight(1f))
            ThemeSelector(theme, onThemeChange)
        }
        if (input?.isBluetooth() == true) {
            Text(
                stringResource(R.string.bluetooth_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TuningPicker(selected = tuningIndex, onSelect = { tuningIndex = it; lockedString = null })

        val statusColor = when {
            !listening -> MaterialTheme.colorScheme.outline
            inTune -> InTuneGreen
            else -> MaterialTheme.colorScheme.error
        }
        val status = when {
            micError -> stringResource(R.string.mic_error)
            hz == null -> stringResource(R.string.play_a_string)
            inTune -> stringResource(R.string.in_tune)
            cents < 0 -> stringResource(R.string.tune_up)
            else -> stringResource(R.string.tune_down)
        }

        Text(
            text = targetMidi?.let { Pitch.nameWithOctave(it) } ?: "–",
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold,
            color = statusColor,
            modifier = Modifier.padding(top = 16.dp),
        )
        TuningGauge(cents = cents, needleColor = statusColor, description = status, modifier = Modifier.fillMaxWidth())
        Text(status, style = MaterialTheme.typography.headlineSmall, color = statusColor)
        LevelMeter(reading.level, hasPitch = listening, modifier = Modifier.fillMaxWidth())
        if (hz != null) {
            Text(
                "%+.1f ¢   •   %.2f Hz".format(cents, hz),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        StringSelector(
            strings = tuning.strings,
            activeIndex = target,
            lockedIndex = lockedString,
            onToggleLock = { lockedString = if (lockedString == it) null else it },
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            stringResource(if (lockedString == null) R.string.mode_auto else R.string.mode_manual),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = noiseFilter,
                onClick = {
                    noiseFilter = !noiseFilter
                    context.settings().edit { putBoolean(PREF_NOISE_FILTER, noiseFilter) }
                },
                label = { Text(stringResource(R.string.noise_filter)) },
            )
            FilterChip(
                selected = reference,
                onClick = {
                    reference = !reference
                    // Lock the string being tuned (or the lowest one) so the tone doesn't follow the mic.
                    if (reference && lockedString == null) lockedString = target ?: 0
                },
                label = {
                    Text(
                        if (toneMidi != null) stringResource(R.string.reference_playing, Pitch.nameWithOctave(toneMidi))
                        else stringResource(R.string.reference_tone)
                    )
                },
            )
        }
        if (noiseFilter) {
            Text(
                stringResource(R.string.noise_filter_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
