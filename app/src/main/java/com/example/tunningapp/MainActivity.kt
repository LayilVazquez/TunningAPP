package com.example.tunningapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.edit
import com.example.tunningapp.ui.TunerScreen
import com.example.tunningapp.ui.theme.AppTheme
import com.example.tunningapp.ui.theme.TunningAPPTheme
import com.example.tunningapp.ui.theme.isDark

private const val PREF_THEME = "theme"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        setContent {
            var theme by remember {
                mutableStateOf(AppTheme.entries.find { it.name == prefs.getString(PREF_THEME, null) } ?: AppTheme.SYSTEM)
            }
            // Status/navigation bar icons must contrast with the chosen palette, not the system setting.
            val dark = theme.isDark()
            LaunchedEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    navigationBarStyle = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                )
            }
            TunningAPPTheme(theme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TunerScreen(
                        theme = theme,
                        onThemeChange = { theme = it; prefs.edit { putString(PREF_THEME, it.name) } },
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}
