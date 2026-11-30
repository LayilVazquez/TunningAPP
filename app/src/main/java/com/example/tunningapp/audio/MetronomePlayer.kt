package com.example.tunningapp.audio

import android.media.AudioTrack
import com.example.tunningapp.dsp.renderClicks
import com.example.tunningapp.model.Subdivision
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

private const val CHUNK = 512 // ~12 ms per write keeps the clicks tight

/** Streams the click track; the UI animation reads [playedFrames] so it stays in step with what is heard. */
class MetronomePlayer {
    @Volatile private var track: AudioTrack? = null

    /** Samples the speaker has played since [play] started, or null when stopped. */
    fun playedFrames(): Long? = track?.let { t ->
        runCatching { t.playbackHeadPosition.toLong() and 0xFFFFFFFFL }.getOrNull() // unsigned 32-bit counter
    }

    /** Clicks at [bpm] quarter notes per minute on every [sub] note until the coroutine is cancelled. */
    suspend fun play(bpm: Int, sub: Subdivision) = withContext(Dispatchers.IO) {
        val t = streamingTrack(CHUNK * 4)
        val buffer = FloatArray(CHUNK)
        var frame = 0L
        try {
            t.play()
            track = t
            while (isActive) {
                renderClicks(buffer, frame, bpm, sub, OUT_RATE)
                t.write(buffer, 0, CHUNK, AudioTrack.WRITE_BLOCKING)
                frame += CHUNK
            }
        } finally {
            track = null
            t.stop()
            t.release()
        }
    }
}
