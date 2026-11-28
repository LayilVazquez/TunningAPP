package com.example.tunningapp.audio

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import com.example.tunningapp.dsp.PitchDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

private const val SAMPLE_RATE = 44100
private const val WINDOW = 4096 // ~93 ms analysed per estimate
private const val HOP = 2048    // new estimate every ~46 ms

/**
 * Emits the detected frequency in Hz (or null for silence) while collected.
 * The microphone is opened on collection and released when collection stops.
 */
@RequiresPermission(Manifest.permission.RECORD_AUDIO)
fun micPitchFlow(): Flow<Float?> = flow {
    val minBytes = AudioRecord.getMinBufferSize(
        SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_FLOAT
    )
    val record = AudioRecord(
        // VOICE_RECOGNITION skips most AGC/noise suppression, which would distort low bass notes.
        MediaRecorder.AudioSource.VOICE_RECOGNITION,
        SAMPLE_RATE,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_FLOAT,
        maxOf(minBytes, WINDOW * Float.SIZE_BYTES),
    )
    try {
        check(record.state == AudioRecord.STATE_INITIALIZED) { "Microphone could not be opened" }
        record.startRecording()
        val detector = PitchDetector(SAMPLE_RATE, WINDOW)
        val window = FloatArray(WINDOW)
        while (currentCoroutineContext().isActive) {
            window.copyInto(window, 0, HOP, WINDOW) // slide the window left by HOP samples
            var read = 0
            while (read < HOP) {
                val n = record.read(window, WINDOW - HOP + read, HOP - read, AudioRecord.READ_BLOCKING)
                check(n >= 0) { "Microphone read failed ($n)" }
                read += n
            }
            emit(detector.detect(window))
        }
    } finally {
        if (record.recordingState == AudioRecord.RECORDSTATE_RECORDING) record.stop()
        record.release()
    }
}.flowOn(Dispatchers.IO)
