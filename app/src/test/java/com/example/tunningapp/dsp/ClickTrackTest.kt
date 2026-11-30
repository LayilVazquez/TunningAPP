package com.example.tunningapp.dsp

import com.example.tunningapp.model.Subdivision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClickTrackTest {
    @Test
    fun pulseLengthFollowsBpmAndSubdivision() {
        assertEquals(22050.0, pulseLength(120, Subdivision.QUARTER, 44100), 1e-9)
        assertEquals(11025.0, pulseLength(120, Subdivision.EIGHTH, 44100), 1e-9)
        assertEquals(44100.0, pulseLength(120, Subdivision.HALF, 44100), 1e-9)
        assertEquals(7350.0, pulseLength(120, Subdivision.TRIPLET, 44100), 1e-9)
    }

    @Test
    fun accentsMarkBarBeatAndSubdivision() {
        val b = Accent.BEAT
        val s = Accent.SUB
        assertEquals(listOf(Accent.BAR, s, s, b, s, s, b, s, s, b, s, s), (0L until 12).map { accentOf(it, Subdivision.TRIPLET) })
        assertEquals(listOf(Accent.BAR, b, Accent.BAR), (0L until 3).map { accentOf(it, Subdivision.HALF) })
        assertEquals(Accent.BAR, accentOf(5, Subdivision.WHOLE))
    }

    @Test
    fun clicksStartOnEveryPulseWithSilenceBetween() {
        val rate = 1000
        val out = FloatArray(4000)
        renderClicks(out, 0, 60, Subdivision.QUARTER, rate) // one click per 1000 samples
        for (start in 0 until 4000 step 1000) {
            assertTrue("click at $start", out[start + 1] != 0f)
            assertTrue("silence after $start", (start + 100 until start + 1000).all { out[it] == 0f })
        }
        // Rendering in chunks gives the same samples as one pass.
        val chunk = FloatArray(1000).also { renderClicks(it, 2000, 60, Subdivision.QUARTER, rate) }
        assertEquals(out.copyOfRange(2000, 3000).toList(), chunk.toList())
    }
}
