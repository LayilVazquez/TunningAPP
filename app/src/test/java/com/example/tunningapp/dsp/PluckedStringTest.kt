package com.example.tunningapp.dsp

import com.example.tunningapp.model.Pitch
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PluckedStringTest {
    private val rate = 44100
    private val detector = PitchDetector(rate, 4096)

    /** The synthesized pluck must itself read as in tune, or the reference would mislead. */
    private fun assertInTune(midi: Int) {
        val freq = Pitch.frequency(midi)
        val note = pluck(freq, rate, 1.0)
        val window = note.copyOfRange(rate / 5, rate / 5 + 4096) // skip the noisy attack
        val hz = detector.detect(window)!!.toDouble()
        val cents = abs(Pitch.cents(hz, freq))
        assertTrue("${Pitch.nameWithOctave(midi)}: $hz Hz is $cents cents off", cents < 1.0)
    }

    @Test fun fiveStringBassLowB() = assertInTune(23)
    @Test fun bassLowE() = assertInTune(28)
    @Test fun guitarLowE() = assertInTune(40)
    @Test fun guitarG() = assertInTune(55)
    @Test fun guitarHighE() = assertInTune(64)

    @Test fun normalisedAndDecays() {
        val note = pluck(Pitch.frequency(40), rate, 3.0)
        assertTrue(note.all { abs(it) <= 1f })
        assertTrue(rms(note.copyOfRange(0, 4096)) > 4 * rms(note.copyOfRange(note.size - 4096, note.size)))
    }
}
