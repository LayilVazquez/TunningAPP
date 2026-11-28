package com.example.tunningapp.dsp

import com.example.tunningapp.model.Pitch
import com.example.tunningapp.ui.components.levelDb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class PitchDetectorTest {
    private val sampleRate = 44100
    private val size = 4096
    private val detector = PitchDetector(sampleRate, size)

    /** Fundamental plus decaying harmonics, roughly like a plucked string. */
    private fun tone(freq: Double, harmonics: Int = 4) = FloatArray(size) { i ->
        (1..harmonics).sumOf { h -> sin(2 * PI * freq * h * i / sampleRate) / h }.toFloat() * 0.3f
    }

    private fun assertDetects(freq: Double) {
        val detected = detector.detect(tone(freq))
        assertNotNull("no pitch for $freq Hz", detected)
        val cents = abs(Pitch.cents(detected!!.toDouble(), freq))
        assertTrue("expected $freq Hz, got $detected Hz ($cents cents off)", cents < 2.0)
    }

    @Test fun guitarLowE() = assertDetects(82.41)
    @Test fun guitarHighE() = assertDetects(329.63)
    @Test fun bassLowE() = assertDetects(41.20)
    @Test fun fiveStringLowB() = assertDetects(30.87)
    @Test fun fiveStringDropA() = assertDetects(27.50)
    @Test fun slightlyFlatA() = assertDetects(108.0)

    @Test fun silenceIsNull() = assertNull(detector.detect(FloatArray(size)))

    @Test fun noiseFilterSettings() {
        val strict = PitchDetector(sampleRate, size, threshold = 0.10f, minRms = 0.015f)
        val hz = strict.detect(tone(82.41))!!.toDouble()
        assertTrue(abs(Pitch.cents(hz, 82.41)) < 2.0)
        val rnd = java.util.Random(1)
        val quietNoise = FloatArray(size) { (rnd.nextGaussian() * 0.01).toFloat() }
        assertNull(strict.detect(quietNoise))
    }

    @Test fun levelMath() {
        val sine = FloatArray(size) { sin(2 * PI * 40 * it / size).toFloat() } // exactly 40 cycles in the window
        assertEquals(0.7071f, rms(sine), 1e-3f)
        assertEquals(0f, levelDb(1f), 1e-6f)
        assertEquals(-20f, levelDb(0.1f), 1e-4f)
        assertEquals(-60f, levelDb(0f), 0f)
    }

    @Test fun pitchMath() {
        assertEquals(440.0, Pitch.frequency(69), 1e-9)
        assertEquals(82.4069, Pitch.frequency(40), 1e-3)
        assertEquals(100.0, Pitch.cents(Pitch.frequency(70), 440.0), 1e-9)
        assertEquals("E2", Pitch.nameWithOctave(40))
        assertEquals("B0", Pitch.nameWithOctave(23))
    }
}
