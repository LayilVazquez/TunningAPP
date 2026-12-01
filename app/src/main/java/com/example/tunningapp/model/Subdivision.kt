package com.example.tunningapp.model

/** Note value the metronome clicks on, as clicks per whole note (redonda). */
enum class Subdivision(val label: String, val perWhole: Int) {
    WHOLE("Whole · redonda", 1),
    HALF("Half · blanca", 2),
    QUARTER("Quarter · negra", 4),
    EIGHTH("Eighth · corchea", 8),
    TRIPLET("Triplet · tresillo", 12),
    SIXTEENTH("16th · semicorchea", 16),
    SEXTUPLET("Sextuplet · seisillo", 24),
}
