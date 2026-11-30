package com.example.tunningapp.audio

import android.media.AudioTrack
import com.example.tunningapp.dsp.pluck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.min

private const val RATE = OUT_RATE
private const val CHUNK = 1024
private const val VOLUME = 0.7f
private const val REPLUCK_SECONDS = 2.5
private const val FADE_SAMPLES = RATE / 50 // 20 ms, avoids a click when stopped mid-note

/**
 * Plays the reference note at [frequency] Hz as a plucked string (Karplus–Strong, see [pluck]),
 * re-plucked every 2.5 s, until the calling coroutine is cancelled. The string's natural
 * overtones keep low bass notes audible on phone speakers.
 */
suspend fun playTone(frequency: Double) = withContext(Dispatchers.IO) {
    val note = pluck(frequency, RATE, REPLUCK_SECONDS)
    for (i in note.indices) note[i] *= VOLUME
    val track = streamingTrack(CHUNK * 4)

    var pos = 0
    try {
        track.play()
        while (isActive) {
            val n = min(CHUNK, note.size - pos)
            track.write(note, pos, n, AudioTrack.WRITE_BLOCKING)
            pos = (pos + n) % note.size
        }
    } finally {
        val fade = FloatArray(FADE_SAMPLES) { i -> note[(pos + i) % note.size] * (1f - i.toFloat() / FADE_SAMPLES) }
        track.write(fade, 0, fade.size, AudioTrack.WRITE_BLOCKING)
        track.stop()
        track.release()
    }
}
