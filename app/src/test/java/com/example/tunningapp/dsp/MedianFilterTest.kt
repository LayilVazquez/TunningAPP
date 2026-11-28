package com.example.tunningapp.dsp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MedianFilterTest {
    @Test fun waitsForMinimumReadings() {
        val f = MedianFilter()
        assertNull(f.add(82f))
        assertNull(f.add(82.2f))
        assertEquals(82.2f, f.add(82.4f)!!, 0f)
    }

    @Test fun dropsOctaveSpike() {
        val f = MedianFilter()
        listOf(82.4f, 82.5f, 164.8f, 82.3f).forEach { f.add(it) }
        assertEquals(82.4f, f.add(82.4f)!!, 0f)
    }

    @Test fun resetStartsOver() {
        val f = MedianFilter()
        repeat(5) { f.add(110f) }
        f.reset()
        assertNull(f.add(82f))
    }
}
