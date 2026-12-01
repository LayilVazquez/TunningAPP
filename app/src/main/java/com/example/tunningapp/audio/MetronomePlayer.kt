package com.example.tunningapp.audio

import android.media.AudioTrack
import com.example.tunningapp.dsp.renderClicks
import com.example.tunningapp.model.Meter
import com.example.tunningapp.model.Subdivision
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference

private const val CHUNK = 512 // ~12 ms per write keeps the clicks tight

/** Streams the click track; the UI animation reads [playedFrames] so it stays in step with what is heard. */
class MetronomePlayer {
    private val track = AtomicReference<AudioTrack?>(null)

    /** Samples the speaker has played since [play] started, or null when stopped. */
    fun playedFrames(): Long? = track.get()?.let { t ->
        runCatching { t.playbackHeadPosition.toLong() and 0xFFFFFFFFL }.getOrNull() // unsigned 32-bit counter
    }

    /** Clicks at [bpm] beats (1/[Meter.unit] notes) per minute on every [sub] note until the coroutine is cancelled. */
    suspend fun play(bpm: Int, meter: Meter, sub: Subdivision) = withContext(Dispatchers.IO) {
        val t = streamingTrack(CHUNK * 4)
        val buffer = FloatArray(CHUNK)
        var frame = 0L
        try {
            t.play()
            track.set(t)
            while (isActive) {
                renderClicks(buffer, frame, bpm, meter, sub, OUT_RATE)
                t.write(buffer, 0, CHUNK, AudioTrack.WRITE_BLOCKING)
                frame += CHUNK
            }
        } finally {
            // A restart starts the new track before the old one unblocks; only clear our own or the animation freezes.
            track.compareAndSet(t, null)
            t.stop()
            t.release()
        }
    }
}
