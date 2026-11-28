package com.example.tunningapp.audio

import android.Manifest
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.AudioEffect
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import android.os.Build
import androidx.annotation.RequiresPermission
import com.example.tunningapp.dsp.MedianFilter
import com.example.tunningapp.dsp.PitchDetector
import com.example.tunningapp.dsp.rms
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

private const val SAMPLE_RATE = 44100
private const val WINDOW = 4096 // ~93 ms analysed per estimate
private const val HOP = 2048    // new estimate every ~46 ms

/** One analysis window: detected frequency in Hz (null = silence / no clear pitch) and its RMS level (1.0 = full scale). */
data class MicReading(val pitch: Float?, val level: Float)

/**
 * Emits a [MicReading] about every 46 ms while collected.
 * [device] = null uses the system default (phone mic, or a plugged-in wired headset).
 * [noiseFilter] trades ~0.1 s of latency for steadier readings in noisy rooms.
 * The microphone (and any Bluetooth routing) is released when collection stops.
 */
@RequiresPermission(Manifest.permission.RECORD_AUDIO)
fun micPitchFlow(context: Context, device: AudioDeviceInfo?, noiseFilter: Boolean): Flow<MicReading> = flow {
    val audioManager = context.getSystemService(AudioManager::class.java)
    val bluetooth = device?.isBluetooth() == true
    val previousMode = audioManager.mode
    val effects = mutableListOf<AudioEffect>()
    var record: AudioRecord? = null
    try {
        // Bluetooth mics only deliver audio in "call" mode, routed to the chosen headset.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && bluetooth) {
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
            check(audioManager.setCommunicationDevice(device!!)) { "Could not connect to ${device.productName}" }
        }
        val minBytes = AudioRecord.getMinBufferSize(
            SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_FLOAT
        )
        val rec = AudioRecord(
            // VOICE_RECOGNITION skips most AGC/noise suppression, which would distort low bass notes.
            if (bluetooth) MediaRecorder.AudioSource.VOICE_COMMUNICATION else MediaRecorder.AudioSource.VOICE_RECOGNITION,
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_FLOAT,
            maxOf(minBytes, WINDOW * Float.SIZE_BYTES),
        ).also { record = it }
        check(rec.state == AudioRecord.STATE_INITIALIZED) { "Microphone could not be opened" }
        if (device != null) rec.preferredDevice = device
        if (bluetooth) {
            // Call mode adds voice processing that would cut sustained notes; turn it off where possible.
            val id = rec.audioSessionId
            effects += listOfNotNull(NoiseSuppressor.create(id), AutomaticGainControl.create(id), AcousticEchoCanceler.create(id))
            effects.forEach { it.enabled = false }
        }

        rec.startRecording()
        // Noise filter: louder gate and stricter periodicity ignore background noise; the median drops outliers.
        val detector = if (noiseFilter) {
            PitchDetector(SAMPLE_RATE, WINDOW, threshold = 0.10f, minRms = 0.015f)
        } else {
            PitchDetector(SAMPLE_RATE, WINDOW)
        }
        val median = MedianFilter()
        val window = FloatArray(WINDOW)
        while (currentCoroutineContext().isActive) {
            window.copyInto(window, 0, HOP, WINDOW) // slide the window left by HOP samples
            var read = 0
            while (read < HOP) {
                val n = rec.read(window, WINDOW - HOP + read, HOP - read, AudioRecord.READ_BLOCKING)
                check(n >= 0) { "Microphone read failed ($n)" }
                read += n
            }
            val pitch = detector.detect(window)
            val filtered = when {
                !noiseFilter -> pitch
                pitch == null -> null.also { median.reset() }
                else -> median.add(pitch)
            }
            emit(MicReading(filtered, rms(window)))
        }
    } finally {
        effects.forEach { it.release() }
        record?.let {
            if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) it.stop()
            it.release()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && bluetooth) {
            audioManager.clearCommunicationDevice()
            audioManager.mode = previousMode
        }
    }
}.flowOn(Dispatchers.IO)
