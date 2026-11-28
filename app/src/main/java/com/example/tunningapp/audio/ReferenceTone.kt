package com.example.tunningapp.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

private const val RATE = 44100
private const val CHUNK = 1024
private const val VOLUME = 0.5f
private const val FADE_SAMPLES = RATE / 50 // 20 ms, avoids clicks at start/stop

/**
 * Plays a continuous reference note at [frequency] Hz until the calling coroutine is cancelled.
 * Harmonics are added because phone speakers can't reproduce low guitar/bass fundamentals;
 * the ear still hears the right pitch from them.
 */
suspend fun playTone(frequency: Double) = withContext(Dispatchers.IO) {
    val track = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setSampleRate(RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
        )
        .setTransferMode(AudioTrack.MODE_STREAM)
        .setBufferSizeInBytes(CHUNK * 4 * Float.SIZE_BYTES)
        .build()

    val step = 2 * PI * frequency / RATE
    var phase = 0.0
    var written = 0
    val buffer = FloatArray(CHUNK)
    fun fill(gain: (Int) -> Float) {
        for (i in buffer.indices) {
            val s = 0.6 * sin(phase) + 0.25 * sin(2 * phase) + 0.1 * sin(3 * phase) + 0.05 * sin(4 * phase)
            buffer[i] = (s * VOLUME * gain(i)).toFloat()
            phase += step
            if (phase > 2 * PI) phase -= 2 * PI // integer harmonics stay continuous across the wrap
        }
    }

    try {
        track.play()
        while (isActive) {
            fill { i -> min(1f, (written + i).toFloat() / FADE_SAMPLES) }
            track.write(buffer, 0, CHUNK, AudioTrack.WRITE_BLOCKING)
            if (written < FADE_SAMPLES) written += CHUNK
        }
    } finally {
        fill { i -> (1f - i.toFloat() / FADE_SAMPLES).coerceAtLeast(0f) } // fade out
        track.write(buffer, 0, CHUNK, AudioTrack.WRITE_BLOCKING)
        track.stop()
        track.release()
    }
}
