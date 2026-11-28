package com.example.tunningapp

import android.content.Context
import android.content.SharedPreferences

/** App preferences (color palette, noise filter) that survive restarts. */
fun Context.settings(): SharedPreferences = getSharedPreferences("settings", Context.MODE_PRIVATE)

const val PREF_THEME = "theme"
const val PREF_NOISE_FILTER = "noise_filter"
