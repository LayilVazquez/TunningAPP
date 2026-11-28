package com.example.tunningapp.model

import kotlin.math.abs

enum class Instrument { GUITAR, BASS }

/** [strings] are MIDI notes ordered from the lowest (thickest) string to the highest. */
data class Tuning(val name: String, val instrument: Instrument, val strings: List<Int>) {

    /** Index of the string whose target pitch is closest (in cents) to [frequency]. */
    fun closestString(frequency: Double): Int =
        strings.indices.minBy { abs(Pitch.cents(frequency, Pitch.frequency(strings[it]))) }
}

private fun guitar(name: String, vararg strings: Int) = Tuning(name, Instrument.GUITAR, strings.toList())
private fun bass(name: String, vararg strings: Int) = Tuning(name, Instrument.BASS, strings.toList())

/** First tuning of each instrument / string count is the default when switching to it. */
val TUNINGS = listOf(
    // 6-string guitar
    guitar("Standard", 40, 45, 50, 55, 59, 64),       // E A D G B E
    guitar("Half step down", 39, 44, 49, 54, 58, 63), // Eb Ab Db Gb Bb Eb
    guitar("Standard D", 38, 43, 48, 53, 57, 62),     // D G C F A D
    guitar("Drop D", 38, 45, 50, 55, 59, 64),         // D A D G B E
    guitar("Drop C#", 37, 44, 49, 54, 58, 63),        // C# G# C# F# A# D#
    guitar("Drop C", 36, 43, 48, 53, 57, 62),         // C G C F A D
    guitar("Drop B", 35, 42, 47, 52, 56, 61),         // B F# B E G# C#
    guitar("Open G", 38, 43, 50, 55, 59, 62),         // D G D G B D
    guitar("Open D", 38, 45, 50, 54, 57, 62),         // D A D F# A D
    guitar("Open E", 40, 47, 52, 56, 59, 64),         // E B E G# B E
    guitar("DADGAD", 38, 45, 50, 55, 57, 62),
    // 7-string guitar
    guitar("Standard", 35, 40, 45, 50, 55, 59, 64),       // B E A D G B E
    guitar("Half step down", 34, 39, 44, 49, 54, 58, 63), // Bb Eb Ab Db Gb Bb Eb
    guitar("Drop A", 33, 40, 45, 50, 55, 59, 64),         // A E A D G B E
    guitar("Standard A", 33, 38, 43, 48, 53, 57, 62),     // A D G C F A D
    // 4-string bass
    bass("Standard", 28, 33, 38, 43),       // E A D G
    bass("Half step down", 27, 32, 37, 42), // Eb Ab Db Gb
    bass("Standard D", 26, 31, 36, 41),     // D G C F
    bass("Drop D", 26, 33, 38, 43),         // D A D G
    bass("Drop C", 24, 31, 36, 41),         // C G C F
    // 5-string bass
    bass("Standard", 23, 28, 33, 38, 43),       // B E A D G
    bass("Half step down", 22, 27, 32, 37, 42), // Bb Eb Ab Db Gb
    bass("Drop A", 21, 28, 33, 38, 43),         // A E A D G (A0 = 27.5 Hz)
)
