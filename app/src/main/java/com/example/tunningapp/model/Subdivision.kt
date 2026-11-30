package com.example.tunningapp.model

/** Note value the metronome clicks on, in a 4/4 bar. BPM always counts quarter notes (negras). */
enum class Subdivision(val label: String, val pulsesPerBar: Int) {
    WHOLE("Whole · redonda", 1),
    HALF("Half · blanca", 2),
    QUARTER("Quarter · negra", 4),
    EIGHTH("Eighth · corchea", 8),
    TRIPLET("Triplet · tresillo", 12),
    SIXTEENTH("16th · semicorchea", 16),
    SEXTUPLET("Sextuplet · seisillo", 24),
}
