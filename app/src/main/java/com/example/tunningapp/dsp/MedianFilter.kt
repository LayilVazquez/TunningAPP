package com.example.tunningapp.dsp

/**
 * Running median over the last [size] pitch readings. A median (unlike an average) drops
 * single wrong readings such as octave jumps at the pluck or a noise burst.
 */
class MedianFilter(private val size: Int = 5, private val minReadings: Int = 3) {
    private val values = ArrayDeque<Float>()

    /** Call on silence so the next note doesn't start from the previous note's readings. */
    fun reset() = values.clear()

    /** Adds a reading; returns the median once [minReadings] are collected, otherwise null. */
    fun add(value: Float): Float? {
        values.addLast(value)
        if (values.size > size) values.removeFirst()
        if (values.size < minReadings) return null
        return values.sorted()[values.size / 2]
    }
}
