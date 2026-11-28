package com.example.tunningapp.model

import kotlin.math.log2
import kotlin.math.pow

/** Equal-temperament helpers. Notes are MIDI numbers (A4 = 69 = 440 Hz). */
object Pitch {
    const val A4_HZ = 440.0
    private val NAMES = arrayOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    fun frequency(midi: Int): Double = A4_HZ * 2.0.pow((midi - 69) / 12.0)

    /** Signed distance in cents from [target] Hz: negative = flat, positive = sharp. */
    fun cents(frequency: Double, target: Double): Double = 1200 * log2(frequency / target)

    fun name(midi: Int): String = NAMES[midi.mod(12)]

    fun nameWithOctave(midi: Int): String = name(midi) + (midi / 12 - 1)
}
