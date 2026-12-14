package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.ui.viewmodel.AppThemePreset

// --- 1. Royal Emerald Scheme ---
private val EmeraldLight = lightColorScheme(
    primary = Color(0xFF0D5C3A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF062D1C),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = Color(0xFFF6FAF7),
    onBackground = Color(0xFF091F16),
    surface = Color.White,
    onSurface = Color(0xFF091F16),
    surfaceVariant = Color(0xFFE8F3EC),
    onSurfaceVariant = Color(0xFF1F4334),
    outline = Color(0xFFB7D5C5)
)

private val EmeraldDark = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF062D1C),
    primaryContainer = Color(0xFF0E4E33),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    background = Color(0xFF06140E),
    onBackground = Color(0xFFF0FDF4),
    surface = Color(0xFF0E2219),
    onSurface = Color(0xFFF0FDF4),
    surfaceVariant = Color(0xFF17382A),
    onSurfaceVariant = Color(0xFFE2F3EA)
)

// --- 2. Midnight Navy Scheme ---
private val NavyLight = lightColorScheme(
    primary = Color(0xFF1E3A8A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF172554),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF1E293B),
    outline = Color(0xFFCBD5E1)
)

private val NavyDark = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF172554),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    background = Color(0xFF0A0F1D),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF131D36),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E2D4E),
    onSurfaceVariant = Color(0xFFE2E8F0)
)

// --- 3. Warm Amber Scheme ---
private val AmberLight = lightColorScheme(
    primary = Color(0xFF92400E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFF0D5C3A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF062D1C),
    background = Color(0xFFFDFBF7),
    onBackground = Color(0xFF261808),
    surface = Color.White,
    onSurface = Color(0xFF261808),
    surfaceVariant = Color(0xFFF3EDE2),
    onSurfaceVariant = Color(0xFF42280E),
    outline = Color(0xFFDACBBA)
)

private val AmberDark = darkColorScheme(
    primary = Color(0xFFFBBF24),
    onPrimary = Color(0xFF451A03),
    primaryContainer = Color(0xFF78350F),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF062D1C),
    background = Color(0xFF170E04),
    onBackground = Color(0xFFFFFBEB),
    surface = Color(0xFF261808),
    onSurface = Color(0xFFFFFBEB),
    surfaceVariant = Color(0xFF3D2710),
    onSurfaceVariant = Color(0xFFFDE68A)
)

// --- 4. High Contrast Slate Scheme ---
private val HighContrastLight = lightColorScheme(
    primary = Color(0xFF0F172A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8F0),
    onPrimaryContainer = Color(0xFF020617),
    secondary = Color(0xFF047857),
    onSecondary = Color.White,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFF8FAFC),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF0F172A),
    outline = Color(0xFF64748B)
)

private val HighContrastDark = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFFFFFFFF)
)

@Composable
fun MadrasaAppTheme(
    themePreset: AppThemePreset = AppThemePreset.EMERALD,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = when (themePreset) {
        AppThemePreset.EMERALD -> if (darkTheme) EmeraldDark else EmeraldLight
        AppThemePreset.NAVY -> if (darkTheme) NavyDark else NavyLight
        AppThemePreset.AMBER -> if (darkTheme) AmberDark else AmberLight
        AppThemePreset.HIGH_CONTRAST -> if (darkTheme) HighContrastDark else HighContrastLight
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Backward compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MadrasaAppTheme(darkTheme = darkTheme, content = content)
}
