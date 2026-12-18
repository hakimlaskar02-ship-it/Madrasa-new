package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.ui.viewmodel.AppThemePreset

data class MadrasaExtraColors(
    val headerBg: Color,
    val headerBgSecondary: Color,
    val headerAccent: Color,
    val headerSubtext: Color,
    val fabContainer: Color,
    val fabContent: Color,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val isDark: Boolean,
    val canvasBgTop: Color,
    val canvasBgBottom: Color,
    val cardBg: Color,
    val cardBgSecondary: Color,
    val cardBorder: Color,
    val navBarBg: Color,
    val goldBorder: Color,
    val brightGold: Color,
    val mintAccent: Color
)

val LocalMadrasaColors = staticCompositionLocalOf {
    MadrasaExtraColors(
        headerBg = LuxuryForestGreen,
        headerBgSecondary = LuxuryDarkEmerald,
        headerAccent = LuxuryBrightGold,
        headerSubtext = LuxuryCreamWhite,
        fabContainer = LuxuryBrightGold,
        fabContent = LuxuryForestGreen,
        previewPrimary = LuxuryDarkEmerald,
        previewSecondary = LuxuryGold,
        isDark = true,
        canvasBgTop = LuxuryForestGreen,
        canvasBgBottom = LuxuryDeepCanvas,
        cardBg = LuxuryDarkCard,
        cardBgSecondary = LuxuryDarkEmerald,
        cardBorder = LuxuryGold.copy(alpha = 0.42f),
        navBarBg = LuxuryNavBg,
        goldBorder = LuxuryGold,
        brightGold = LuxuryBrightGold,
        mintAccent = LuxuryMintGreen
    )
}

// --- 0. Royal Turquoise & Gold Scheme (Samarkand Turquoise) ---
private val TurquoiseLight = lightColorScheme(
    primary = Color(0xFF086375),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCF2F4),
    onPrimaryContainer = Color(0xFF04323C),
    secondary = LuxuryGold,
    onSecondary = LuxuryForestGreen,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = Color(0xFFF3FAFA),
    onBackground = Color(0xFF06252C),
    surface = Color.White,
    onSurface = Color(0xFF06252C),
    surfaceVariant = Color(0xFFE0F2F4),
    onSurfaceVariant = Color(0xFF1A4B54),
    outline = Color(0xFFA7D4DA)
)

private val TurquoiseDark = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF032329),
    primaryContainer = Color(0xFF0B4652),
    onPrimaryContainer = Color(0xFFCCF2F4),
    secondary = LuxuryBrightGold,
    onSecondary = Color(0xFF2D1800),
    secondaryContainer = Color(0xFF3E2B07),
    onSecondaryContainer = LuxuryBrightGold,
    background = Color(0xFF031B22),
    onBackground = LuxuryCreamWhite,
    surface = Color(0xFF072B35),
    onSurface = LuxuryCreamWhite,
    surfaceVariant = Color(0xFF0E3D4A),
    onSurfaceVariant = Color(0xFFCFFAFE),
    outline = LuxuryGold.copy(alpha = 0.45f)
)

// --- 1. Luxury Emerald + Royal Gold Scheme (DEFAULT matching Reference Image 1) ---
private val EmeraldLight = lightColorScheme(
    primary = LuxuryRoyalEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF002D20),
    secondary = LuxuryGold,
    onSecondary = LuxuryForestGreen,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = LuxuryCreamWhite,
    onBackground = Color(0xFF05241A),
    surface = Color.White,
    onSurface = Color(0xFF05241A),
    surfaceVariant = Color(0xFFE6F2EC),
    onSurfaceVariant = Color(0xFF1D4738),
    outline = Color(0xFF9AC5B4)
)

private val EmeraldDark = darkColorScheme(
    primary = LuxuryMintGreen,
    onPrimary = LuxuryForestGreen,
    primaryContainer = LuxuryDarkEmerald,
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = LuxuryBrightGold,
    onSecondary = LuxuryForestGreen,
    secondaryContainer = Color(0xFF3A2D0B),
    onSecondaryContainer = LuxuryBrightGold,
    background = LuxuryForestGreen,
    onBackground = LuxuryCreamWhite,
    surface = LuxuryDarkCard,
    onSurface = LuxuryCreamWhite,
    surfaceVariant = LuxuryDarkEmerald,
    onSurfaceVariant = Color(0xFFCFE8DD),
    outline = LuxuryGold.copy(alpha = 0.48f)
)

// --- 2. Rich Dark Royal Sapphire & Gold Scheme (DEFAULT) ---
private val NavyLight = darkColorScheme(
    primary = Color(0xFF2B7DE9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF194B99),
    onPrimaryContainer = Color(0xFFE6F1FF),
    secondary = LuxuryBrightGold,
    onSecondary = Color(0xFF041A3E),
    secondaryContainer = Color(0xFF3A2B07),
    onSecondaryContainer = LuxuryBrightGold,
    background = Color(0xFF0A244E),
    onBackground = Color.White,
    surface = Color(0xFF11356E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A4994),
    onSurfaceVariant = Color(0xFFCDE2FC),
    surfaceContainerLowest = Color(0xFF071A3C),
    surfaceContainerLow = Color(0xFF0C2654),
    surfaceContainer = Color(0xFF0E2D63),
    surfaceContainerHigh = Color(0xFF11356E),
    surfaceContainerHighest = Color(0xFF18458D),
    surfaceDim = Color(0xFF071A3C),
    surfaceBright = Color(0xFF18458D),
    outline = Color(0xFF3E7BD6),
    error = DangerCoral,
    onError = Color(0xFF2D0409),
    errorContainer = Color(0xFF471525),
    onErrorContainer = Color(0xFFFCA5A5)
)

private val NavyDark = darkColorScheme(
    primary = SkyBlueBright,
    onPrimary = Color(0xFF061B3A),
    primaryContainer = NavyHeaderMid,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = LuxuryBrightGold,
    onSecondary = Color(0xFF2D1800),
    background = DarkBackground,
    onBackground = Color.White,
    surface = DarkSurface,
    onSurface = Color.White,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFD8E7FB),
    surfaceContainerLowest = Color(0xFF030F24),
    surfaceContainerLow = Color(0xFF071B3B),
    surfaceContainer = Color(0xFF0A224A),
    surfaceContainerHigh = DarkSurface,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = LuxuryGold.copy(alpha = 0.45f),
    error = DangerCoral,
    onError = Color(0xFF2D0409),
    errorContainer = Color(0xFF471525),
    onErrorContainer = Color(0xFFFCA5A5)
)

// --- 3. Warm Amber Scheme ---
private val AmberLight = lightColorScheme(
    primary = Color(0xFF92400E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFF047857),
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
    primary = LuxuryBrightGold,
    onPrimary = Color(0xFF361503),
    primaryContainer = Color(0xFF6A310B),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = LuxuryMintGreen,
    onSecondary = NavyDeepText,
    background = Color(0xFF1D1105),
    onBackground = Color(0xFFFFFBEB),
    surface = Color(0xFF2B1A09),
    onSurface = Color(0xFFFFFBEB),
    surfaceVariant = Color(0xFF402810),
    onSurfaceVariant = Color(0xFFFDE68A),
    outline = LuxuryGold.copy(alpha = 0.48f)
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
    secondary = LuxuryMintGreen,
    onSecondary = Color(0xFF000000),
    background = Color(0xFF060A0F),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFFFFFFFF),
    outline = LuxuryBrightGold.copy(alpha = 0.55f)
)

fun extraColorsForPreset(preset: AppThemePreset, darkTheme: Boolean = false): MadrasaExtraColors {
    return when (preset) {
        AppThemePreset.ROYAL_TURQUOISE -> MadrasaExtraColors(
            headerBg = Color(0xFF032A34),
            headerBgSecondary = Color(0xFF094E5E),
            headerAccent = LuxuryBrightGold,
            headerSubtext = Color(0xFFCCFBF1),
            fabContainer = LuxuryBrightGold,
            fabContent = Color(0xFF032A34),
            previewPrimary = Color(0xFF086375),
            previewSecondary = LuxuryGold,
            isDark = darkTheme,
            canvasBgTop = if (darkTheme) Color(0xFF032028) else Color(0xFFF3FAFA),
            canvasBgBottom = if (darkTheme) Color(0xFF021318) else Color(0xFFE4F4F6),
            cardBg = if (darkTheme) Color(0xFF062730) else Color.White,
            cardBgSecondary = if (darkTheme) Color(0xFF0B3D4A) else Color(0xFFE8F7F9),
            cardBorder = if (darkTheme) LuxuryGold.copy(alpha = 0.42f) else Color(0xFF086375).copy(alpha = 0.22f),
            navBarBg = Color(0xFF021B22),
            goldBorder = LuxuryGold,
            brightGold = LuxuryBrightGold,
            mintAccent = Color(0xFF2DD4BF)
        )
        AppThemePreset.EMERALD -> MadrasaExtraColors(
            headerBg = Color(0xFF033B1C),
            headerBgSecondary = Color(0xFF086631),
            headerAccent = LuxuryBrightGold,
            headerSubtext = Color.White,
            fabContainer = LuxuryBrightGold,
            fabContent = Color(0xFF033B1C),
            previewPrimary = Color(0xFF086631),
            previewSecondary = LuxuryGold,
            isDark = darkTheme,
            canvasBgTop = if (darkTheme) Color(0xFF032B15) else Color(0xFFF2FAF5),
            canvasBgBottom = if (darkTheme) Color(0xFF021B0D) else Color(0xFFE6F4EC),
            cardBg = if (darkTheme) Color(0xFF04361A) else Color.White,
            cardBgSecondary = if (darkTheme) Color(0xFF064A24) else Color(0xFFEBF5EF),
            cardBorder = if (darkTheme) LuxuryGold.copy(alpha = 0.42f) else Color(0xFF086631).copy(alpha = 0.20f),
            navBarBg = Color(0xFF022612),
            goldBorder = LuxuryGold,
            brightGold = LuxuryBrightGold,
            mintAccent = LuxuryMintGreen
        )
        AppThemePreset.NAVY -> MadrasaExtraColors(
            headerBg = NavyHeaderTop,
            headerBgSecondary = NavyHeaderMid,
            headerAccent = LuxuryBrightGold,
            headerSubtext = Color(0xFFE8F1FC),
            fabContainer = Color(0xFF2B7DE9),
            fabContent = Color.White,
            previewPrimary = Color(0xFF11356E),
            previewSecondary = LuxuryBrightGold,
            isDark = darkTheme,
            canvasBgTop = if (darkTheme) DarkBackground else Color(0xFF0A244E),
            canvasBgBottom = if (darkTheme) Color(0xFF041229) else Color(0xFF071A3C),
            cardBg = if (darkTheme) DarkSurface else Color(0xFF11356E),
            cardBgSecondary = if (darkTheme) DarkSurfaceVariant else Color(0xFF1A4994),
            cardBorder = if (darkTheme) LuxuryGold.copy(alpha = 0.45f) else Color(0xFF3E7BD6),
            navBarBg = NavyNavBgColor,
            goldBorder = LuxuryGold,
            brightGold = LuxuryBrightGold,
            mintAccent = SkyBlueBright
        )
        AppThemePreset.AMBER -> MadrasaExtraColors(
            headerBg = Color(0xFF361705),
            headerBgSecondary = Color(0xFF5C2A0C),
            headerAccent = LuxuryBrightGold,
            headerSubtext = Color(0xFFFEF3C7),
            fabContainer = LuxuryBrightGold,
            fabContent = Color(0xFF361705),
            previewPrimary = Color(0xFF92400E),
            previewSecondary = Color(0xFF047857),
            isDark = darkTheme,
            canvasBgTop = if (darkTheme) Color(0xFF1F1206) else Color(0xFFFDFBF7),
            canvasBgBottom = if (darkTheme) Color(0xFF140B03) else Color(0xFFF5EFE4),
            cardBg = if (darkTheme) Color(0xFF2B1A09) else Color.White,
            cardBgSecondary = if (darkTheme) Color(0xFF3E260E) else Color(0xFFF8F2E6),
            cardBorder = if (darkTheme) LuxuryGold.copy(alpha = 0.45f) else Color(0xFF92400E).copy(alpha = 0.22f),
            navBarBg = Color(0xFF1A0F04),
            goldBorder = LuxuryGold,
            brightGold = LuxuryBrightGold,
            mintAccent = LuxuryMintGreen
        )
        AppThemePreset.HIGH_CONTRAST -> MadrasaExtraColors(
            headerBg = Color(0xFF0B1120),
            headerBgSecondary = Color(0xFF1E293B),
            headerAccent = LuxuryBrightGold,
            headerSubtext = Color(0xFFE2E8F0),
            fabContainer = LuxuryBrightGold,
            fabContent = Color(0xFF0B1120),
            previewPrimary = Color(0xFF0F172A),
            previewSecondary = LuxuryMintGreen,
            isDark = darkTheme,
            canvasBgTop = if (darkTheme) Color(0xFF060A0F) else Color(0xFFFFFFFF),
            canvasBgBottom = if (darkTheme) Color(0xFF020408) else Color(0xFFF1F5F9),
            cardBg = if (darkTheme) Color(0xFF0F172A) else Color.White,
            cardBgSecondary = if (darkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC),
            cardBorder = if (darkTheme) LuxuryBrightGold.copy(alpha = 0.55f) else Color(0xFF0F172A).copy(alpha = 0.25f),
            navBarBg = Color(0xFF060A0F),
            goldBorder = LuxuryGold,
            brightGold = LuxuryBrightGold,
            mintAccent = LuxuryMintGreen
        )
    }
}

private val NavyNavBgColor = Color(0xFF072B5E)

@Composable
fun MadrasaAppTheme(
    themePreset: AppThemePreset = AppThemePreset.NAVY,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = when (themePreset) {
        AppThemePreset.ROYAL_TURQUOISE -> if (darkTheme) TurquoiseDark else TurquoiseLight
        AppThemePreset.EMERALD -> if (darkTheme) EmeraldDark else EmeraldLight
        AppThemePreset.NAVY -> if (darkTheme) NavyDark else NavyLight
        AppThemePreset.AMBER -> if (darkTheme) AmberDark else AmberLight
        AppThemePreset.HIGH_CONTRAST -> if (darkTheme) HighContrastDark else HighContrastLight
    }
    val extraColors = extraColorsForPreset(themePreset, darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                // Top header is deep royal navy blue, so status bar icons stay light/white
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(LocalMadrasaColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MadrasaAppTheme(darkTheme = darkTheme, content = content)
}
