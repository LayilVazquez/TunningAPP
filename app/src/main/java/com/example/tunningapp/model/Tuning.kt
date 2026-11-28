package com.example.tunningapp.model

import kotlin.math.abs

enum class Instrument { GUITAR, BASS }

/** [strings] are MIDI notes ordered from the lowest (thickest) string to the highest. */
data class Tuning(val name: String, val instrument: Instrument, val strings: List<Int>) {

    /** Index of the string whose target pitch is closest (in cents) to [frequency]. */
    fun closestString(frequency: Double): Int =
        strings.indices.minBy { abs(Pitch.cents(frequency, Pitch.frequency(strings[it]))) }
}

val TUNINGS = listOf(
    Tuning("Standard", Instrument.GUITAR, listOf(40, 45, 50, 55, 59, 64)),       // E A D G B E
    Tuning("Drop D", Instrument.GUITAR, listOf(38, 45, 50, 55, 59, 64)),         // D A D G B E
    Tuning("Half step down", Instrument.GUITAR, listOf(39, 44, 49, 54, 58, 63)), // Eb Ab Db Gb Bb Eb
    Tuning("Open G", Instrument.GUITAR, listOf(38, 43, 50, 55, 59, 62)),         // D G D G B D
    Tuning("DADGAD", Instrument.GUITAR, listOf(38, 45, 50, 55, 57, 62)),
    Tuning("Standard", Instrument.BASS, listOf(28, 33, 38, 43)),                 // E A D G
    Tuning("Drop D", Instrument.BASS, listOf(26, 33, 38, 43)),                   // D A D G
    Tuning("Half step down", Instrument.BASS, listOf(27, 32, 37, 42)),
    Tuning("5-string", Instrument.BASS, listOf(23, 28, 33, 38, 43)),             // B E A D G
)
