package com.example.tunningapp.dsp

import com.example.tunningapp.model.Meter
import com.example.tunningapp.model.Subdivision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClickTrackTest {
    private val m44 = Meter.FOUR_FOUR

    @Test
    fun pulseLengthFollowsBpmAndSubdivision() {
        assertEquals(22050.0, pulseLength(120, m44, Subdivision.QUARTER, 44100), 1e-9)
        assertEquals(11025.0, pulseLength(120, m44, Subdivision.EIGHTH, 44100), 1e-9)
        assertEquals(44100.0, pulseLength(120, m44, Subdivision.HALF, 44100), 1e-9)
        assertEquals(7350.0, pulseLength(120, m44, Subdivision.TRIPLET, 44100), 1e-9)
        // In x/8 the BPM counts eighth notes.
        assertEquals(22050.0, pulseLength(120, Meter.THREE_EIGHT, Subdivision.EIGHTH, 44100), 1e-9)
    }

    @Test
    fun accentsMarkBarBeatAndSubdivision() {
        val b = Accent.BEAT
        val s = Accent.SUB
        assertEquals(listOf(Accent.BAR, s, s, b, s, s, b, s, s, b, s, s), (0L until 12).map { accentOf(it, m44, Subdivision.TRIPLET) })
        assertEquals(listOf(Accent.BAR, b, Accent.BAR), (0L until 3).map { accentOf(it, m44, Subdivision.HALF) })
        assertEquals(Accent.BAR, accentOf(5, m44, Subdivision.WHOLE))
        assertEquals(listOf(Accent.BAR, s, b, s, b, s, Accent.BAR), (0L until 7).map { accentOf(it, Meter.THREE_FOUR, Subdivision.EIGHTH) })
        assertEquals(listOf(Accent.BAR, s, s, b, s, s), (0L until 6).map { accentOf(it, Meter.TWO_EIGHT, Subdivision.SEXTUPLET) })
        assertEquals(listOf(Accent.BAR, b, Accent.BAR), (0L until 3).map { accentOf(it, Meter.FOUR_EIGHT, Subdivision.QUARTER) })
    }

    @Test
    fun onlyNoteValuesThatFitTheBeatsAreOffered() {
        assertEquals(3, Meter.THREE_FOUR.pulsesPerBar(Subdivision.QUARTER))
        assertEquals(2, Meter.TWO_SIXTEEN.pulsesPerBar(Subdivision.SIXTEENTH))
        assertNull(Meter.THREE_FOUR.pulsesPerBar(Subdivision.HALF))
        assertNull(Meter.THREE_FOUR.pulsesPerBar(Subdivision.WHOLE))
        assertNull(Meter.THREE_EIGHT.pulsesPerBar(Subdivision.QUARTER))
        assertNull(Meter.TWO_SIXTEEN.pulsesPerBar(Subdivision.TRIPLET))
        // Every meter's own beat note fits, so switching meters never leaves an invalid click.
        Meter.entries.forEach { assertEquals(it.beats, it.pulsesPerBar(it.beatNote)) }
    }

    @Test
    fun clicksStartOnEveryPulseWithSilenceBetween() {
        val rate = 1000
        val out = FloatArray(4000)
        renderClicks(out, 0, 60, m44, Subdivision.QUARTER, rate) // one click per 1000 samples
        for (start in 0 until 4000 step 1000) {
            assertTrue("click at $start", out[start + 1] != 0f)
            assertTrue("silence after $start", (start + 100 until start + 1000).all { out[it] == 0f })
        }
        // Rendering in chunks gives the same samples as one pass.
        val chunk = FloatArray(1000).also { renderClicks(it, 2000, 60, m44, Subdivision.QUARTER, rate) }
        assertEquals(out.copyOfRange(2000, 3000).toList(), chunk.toList())
    }
}
