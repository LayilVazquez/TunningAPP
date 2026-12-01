package com.example.tunningapp.model

/** Time signature: [beats] per bar of 1/[unit] notes. BPM counts that beat unit. */
enum class Meter(val beats: Int, val unit: Int) {
    TWO_FOUR(2, 4), THREE_FOUR(3, 4), FOUR_FOUR(4, 4),
    TWO_EIGHT(2, 8), THREE_EIGHT(3, 8), FOUR_EIGHT(4, 8),
    TWO_SIXTEEN(2, 16), THREE_SIXTEEN(3, 16), FOUR_SIXTEEN(4, 16);

    val label get() = "$beats/$unit"

    /** The note value of one beat: the click used when the current one doesn't fit. */
    val beatNote get() = Subdivision.entries.first { it.perWhole == unit }

    /** Clicks of [sub] in one bar, or null when [sub] doesn't line up with the beats (e.g. half notes in 3/4). */
    fun pulsesPerBar(sub: Subdivision): Int? {
        val fits = sub.perWhole % unit == 0 || (unit % sub.perWhole == 0 && beats * sub.perWhole % unit == 0)
        return if (fits) beats * sub.perWhole / unit else null
    }
}
