package com.example.tunningapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/** User-selectable color palettes. SYSTEM follows Android (Material You wallpaper colors, light/dark). [glow] adds neon halos. */
enum class AppTheme(val label: String, val glow: Boolean = false) {
    SYSTEM("System"),
    DARK("Dark"),
    DARK_BLUE("Dark blue"),
    RED("Red"),
    DARK_RED("Dark red"),
    PURPLE("Purple night"),
    NEON("Neon", glow = true),
    NEON_GREEN("Neon green", glow = true),
    NEON_BLUE("Neon blue", glow = true),
    GREEN_NEO("Green Neo", glow = true),
    LIGHT("Light"),
}

// Off-tune status color for dark palettes: orange stays distinct from both red accents and the in-tune green.
private val OffTuneOrange = Color(0xFFFFB74D)

/** Dark palette with light (tone ~80) accents so black-on-accent and white-on-container text keep >= 4.5:1 contrast. */
private fun darkPalette(background: Color, surface: Color, accent: Color, accentContainer: Color) = darkColorScheme(
    primary = accent,
    onPrimary = Color.Black,
    secondaryContainer = accentContainer,
    onSecondaryContainer = Color.White,
    background = background,
    onBackground = Color(0xFFECECEC),
    surface = background,
    onSurface = Color(0xFFECECEC),
    surfaceVariant = surface,
    onSurfaceVariant = Color(0xFFBDBDBD),
    surfaceContainer = surface,
    surfaceContainerHigh = surface,
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFF4A4A4A),
    error = OffTuneOrange,
)

// Neon: deep-violet background, electric-green accent, glowing blue outlines, violet selections.
private val NeonPalette = darkPalette(Color(0xFF0D0221), Color(0xFF1B0A3A), Color(0xFF39FF14), Color(0xFF5A189A)).copy(
    secondary = Color(0xFF00B4FF),
    tertiary = Color(0xFFB026FF),
    outline = Color(0xFF00B4FF),
    outlineVariant = Color(0xFF1F4E8C),
)

// Neon green: near-black with a lime glow.
private val NeonGreenPalette = darkPalette(Color(0xFF060B06), Color(0xFF102010), Color(0xFF39FF14), Color(0xFF1B5E20)).copy(
    outline = Color(0xFF1FAA1F),
    outlineVariant = Color(0xFF145214),
)

// Neon blue: midnight blue with a cyan glow.
private val NeonBluePalette = darkPalette(Color(0xFF020B1A), Color(0xFF0A1A33), Color(0xFF00E5FF), Color(0xFF0D47A1)).copy(
    outline = Color(0xFF2979FF),
    outlineVariant = Color(0xFF12306B),
)

// Green Neo: terminal phosphor green on pure black, green-tinted text too.
private val GreenNeoPalette = darkPalette(Color.Black, Color(0xFF0A140A), Color(0xFF00FF41), Color(0xFF003B00)).copy(
    onBackground = Color(0xFFB8FFC8),
    onSurface = Color(0xFFB8FFC8),
    onSurfaceVariant = Color(0xFF7FD98F),
    outline = Color(0xFF008F11),
    outlineVariant = Color(0xFF0D2B0D),
)

private val LightPalette = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFD6E4FF),
    onSecondaryContainer = Color(0xFF0D2A5C),
    background = Color.White,
    surface = Color.White,
    error = Color(0xFFC62828),
)

@Composable
fun AppTheme.isDark(): Boolean = when (this) {
    AppTheme.SYSTEM -> isSystemInDarkTheme()
    AppTheme.LIGHT -> false
    else -> true
}

@Composable
fun AppTheme.colorScheme(): ColorScheme = when (this) {
    AppTheme.SYSTEM -> {
        val dark = isSystemInDarkTheme()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val context = LocalContext.current
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else if (dark) {
            darkColorScheme(primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80)
        } else {
            lightColorScheme(primary = Purple40, secondary = PurpleGrey40, tertiary = Pink40)
        }
    }
    AppTheme.DARK -> darkPalette(Color(0xFF121212), Color(0xFF1E1E1E), Color(0xFF80CBC4), Color(0xFF00695C))
    AppTheme.DARK_BLUE -> darkPalette(Color(0xFF0A1929), Color(0xFF132F4C), Color(0xFF90CAF9), Color(0xFF1565C0))
    AppTheme.RED -> darkPalette(Color(0xFF1A1A1A), Color(0xFF2A2A2A), Color(0xFFFF5252), Color(0xFFC62828))
    AppTheme.DARK_RED -> darkPalette(Color(0xFF1A0505), Color(0xFF2D0B0B), Color(0xFFEF9A9A), Color(0xFF7F1D1D))
    AppTheme.PURPLE -> darkPalette(Color(0xFF140F1F), Color(0xFF241B35), Color(0xFFCE93D8), Color(0xFF5E35B1))
    AppTheme.NEON -> NeonPalette
    AppTheme.NEON_GREEN -> NeonGreenPalette
    AppTheme.NEON_BLUE -> NeonBluePalette
    AppTheme.GREEN_NEO -> GreenNeoPalette
    AppTheme.LIGHT -> LightPalette
}

@Composable
fun TunningAPPTheme(theme: AppTheme = AppTheme.SYSTEM, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNeonGlow provides theme.glow) {
        MaterialTheme(colorScheme = theme.colorScheme(), typography = Typography, content = content)
    }
}
