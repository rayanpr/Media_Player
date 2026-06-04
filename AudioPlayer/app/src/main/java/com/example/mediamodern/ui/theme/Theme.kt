package com.example.mediamodern.ui.theme

import android.app.Activity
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.core.view.WindowCompat
import com.example.mediamodern.R

/* ==================================================================
 *  XML-driven color scheme factories
 *  Reads from res/values/colors.xml + res/values-night/colors.xml
 * ================================================================== */
@Composable
private fun xmlElegantDark(): ColorScheme {
    val primary = colorResource(R.color.modern_primary)
    val secondary = colorResource(R.color.modern_secondary)
    val accent = colorResource(R.color.modern_accent)
    val bg = colorResource(R.color.elegant_background)
    val surface = colorResource(R.color.elegant_surface)
    val surfaceVariant = colorResource(R.color.elegant_surface_variant)
    val onBg = colorResource(R.color.color_on_background)
    val onSurface = colorResource(R.color.color_on_surface)
    val onSurfaceVariant = colorResource(R.color.color_on_surface_variant)
    return darkColorScheme(
        primary = primary, onPrimary = Color.White,
        primaryContainer = primary.copy(alpha = 0.15f), onPrimaryContainer = primary,
        secondary = secondary, onSecondary = Color.White,
        secondaryContainer = secondary.copy(alpha = 0.15f), onSecondaryContainer = secondary,
        tertiary = accent, onTertiary = Color.White,
        background = bg, onBackground = onBg,
        surface = surface, onSurface = onSurface,
        surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
        outline = Color(0xFF2E2B26), outlineVariant = Color(0xFF23211C),
        surfaceTint = primary.copy(alpha = 0.3f),
        error = Color(0xFFEF4444), onError = Color.White,
        errorContainer = Color(0xFFEF4444).copy(alpha = 0.15f), onErrorContainer = Color(0xFFEF4444)
    )
}

@Composable
private fun xmlElegantLight(): ColorScheme {
    val primary = colorResource(R.color.modern_primary)
    val primaryDark = colorResource(R.color.modern_primary_dark)
    val secondary = colorResource(R.color.modern_secondary)
    val accent = colorResource(R.color.modern_accent)
    val bg = colorResource(R.color.elegant_background)
    val surface = colorResource(R.color.elegant_surface)
    val surfaceVariant = colorResource(R.color.elegant_surface_variant)
    val onBg = colorResource(R.color.color_on_background)
    val onSurface = colorResource(R.color.color_on_surface)
    val onSurfaceVariant = colorResource(R.color.color_on_surface_variant)
    return lightColorScheme(
        primary = primary, onPrimary = Color.White,
        primaryContainer = primary.copy(alpha = 0.1f), onPrimaryContainer = primaryDark,
        secondary = secondary, onSecondary = Color.White,
        secondaryContainer = secondary.copy(alpha = 0.1f), onSecondaryContainer = primaryDark,
        tertiary = accent, onTertiary = Color.White,
        background = bg, onBackground = onBg,
        surface = surface, onSurface = onSurface,
        surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
        outline = Color(0xFFE5E2DC), outlineVariant = Color(0xFFF0EDE8),
        surfaceTint = primary.copy(alpha = 0.3f),
        error = Color(0xFFEF4444), onError = Color.White,
        errorContainer = Color(0xFFEF4444).copy(alpha = 0.1f), onErrorContainer = Color(0xFFEF4444)
    )
}

@Composable
private fun xmlVibrantDark(): ColorScheme {
    val primary = colorResource(R.color.vibrant_primary)
    val secondary = colorResource(R.color.vibrant_secondary)
    val tertiary = colorResource(R.color.vibrant_tertiary)
    return darkColorScheme(
        primary = primary, onPrimary = Color.White,
        primaryContainer = primary.copy(alpha = 0.2f), onPrimaryContainer = primary,
        secondary = secondary, onSecondary = Color.White,
        tertiary = tertiary, onTertiary = Color.White,
        background = Color(0xFF0E0B14), onBackground = Color(0xFFF5F0FF),
        surface = Color(0xFF161222), onSurface = Color(0xFFF5F0FF),
        surfaceVariant = Color(0xFF1E1830), onSurfaceVariant = Color(0xFFB8A9D6),
        outline = Color(0xFF2D2540), outlineVariant = Color(0xFF231C33),
        error = Color(0xFFEF4444), onError = Color.White,
        surfaceTint = primary.copy(alpha = 0.3f)
    )
}

@Composable
private fun xmlVibrantLight(): ColorScheme {
    val primary = colorResource(R.color.vibrant_primary)
    val secondary = colorResource(R.color.vibrant_secondary)
    val tertiary = colorResource(R.color.vibrant_tertiary)
    return lightColorScheme(
        primary = primary, onPrimary = Color.White,
        primaryContainer = primary.copy(alpha = 0.1f), onPrimaryContainer = Color(0xFF3B1F8A),
        secondary = secondary, onSecondary = Color.White,
        tertiary = tertiary, onTertiary = Color.White,
        background = Color(0xFFF8F5FF), onBackground = Color(0xFF1C1730),
        surface = Color.White, onSurface = Color(0xFF1C1730),
        surfaceVariant = Color(0xFFF0EBFF), onSurfaceVariant = Color(0xFF4A4370),
        outline = Color(0xFFCEC6E0), outlineVariant = Color(0xFFE8E0F5),
        error = Color(0xFFEF4444), onError = Color.White,
        surfaceTint = primary.copy(alpha = 0.3f)
    )
}

/* ==================================================================
 *  Forest scheme — Emerald Green
 * ================================================================== */
@Composable
private fun forestDark(): ColorScheme = darkColorScheme(
    primary = ForestPrimary, onPrimary = Color.White,
    primaryContainer = ForestPrimary.copy(alpha = 0.2f), onPrimaryContainer = ForestPrimary,
    secondary = ForestSecondary, onSecondary = Color.White,
    tertiary = ForestTertiary, onTertiary = Color.White,
    background = ForestBackgroundDark, onBackground = Color(0xFFF0FDF4),
    surface = ForestSurfaceDark, onSurface = Color(0xFFF0FDF4),
    surfaceVariant = Color(0xFF0A1F15), onSurfaceVariant = Color(0xFF8FD9B0),
    outline = Color(0xFF1A3328), outlineVariant = Color(0xFF0F261C),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = ForestPrimary.copy(alpha = 0.3f)
)

@Composable
private fun forestLight(): ColorScheme = lightColorScheme(
    primary = ForestPrimary, onPrimary = Color.White,
    primaryContainer = ForestPrimary.copy(alpha = 0.1f), onPrimaryContainer = Color(0xFF064E3B),
    secondary = ForestSecondary, onSecondary = Color.White,
    tertiary = ForestTertiary, onTertiary = Color.White,
    background = ForestBackgroundLight, onBackground = Color(0xFF064E3B),
    surface = ForestSurfaceLight, onSurface = Color(0xFF064E3B),
    surfaceVariant = Color(0xFFE8F5EC), onSurfaceVariant = Color(0xFF2D6A4F),
    outline = Color(0xFFC0DCC8), outlineVariant = Color(0xFFD8EDE0),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = ForestPrimary.copy(alpha = 0.3f)
)

/* ==================================================================
 *  Ocean scheme — Sky Blue
 * ================================================================== */
@Composable
private fun oceanDark(): ColorScheme = darkColorScheme(
    primary = OceanPrimary, onPrimary = Color.White,
    primaryContainer = OceanPrimary.copy(alpha = 0.2f), onPrimaryContainer = OceanPrimary,
    secondary = OceanSecondary, onSecondary = Color.White,
    tertiary = OceanTertiary, onTertiary = Color.White,
    background = OceanBackgroundDark, onBackground = Color(0xFFF0F9FF),
    surface = OceanSurfaceDark, onSurface = Color(0xFFF0F9FF),
    surfaceVariant = Color(0xFF0A1628), onSurfaceVariant = Color(0xFF93C5F8),
    outline = Color(0xFF1A2D4A), outlineVariant = Color(0xFF0F1E35),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = OceanPrimary.copy(alpha = 0.3f)
)

@Composable
private fun oceanLight(): ColorScheme = lightColorScheme(
    primary = OceanPrimary, onPrimary = Color.White,
    primaryContainer = OceanPrimary.copy(alpha = 0.1f), onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = OceanSecondary, onSecondary = Color.White,
    tertiary = OceanTertiary, onTertiary = Color.White,
    background = OceanBackgroundLight, onBackground = Color(0xFF0C4A6E),
    surface = OceanSurfaceLight, onSurface = Color(0xFF0C4A6E),
    surfaceVariant = Color(0xFFE8F4FF), onSurfaceVariant = Color(0xFF2A6A9A),
    outline = Color(0xFFC6E0F0), outlineVariant = Color(0xFFE0EEFF),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = OceanPrimary.copy(alpha = 0.3f)
)

/* ==================================================================
 *  Gold scheme — Amber/Gold
 * ================================================================== */
@Composable
private fun goldDark(): ColorScheme = darkColorScheme(
    primary = GoldPrimary, onPrimary = Color.White,
    primaryContainer = GoldPrimary.copy(alpha = 0.2f), onPrimaryContainer = GoldPrimary,
    secondary = GoldSecondary, onSecondary = Color.White,
    tertiary = GoldTertiary, onTertiary = Color.White,
    background = GoldBackgroundDark, onBackground = Color(0xFFFFFBEB),
    surface = GoldSurfaceDark, onSurface = Color(0xFFFFFBEB),
    surfaceVariant = Color(0xFF1A1206), onSurfaceVariant = Color(0xFFFCD34D),
    outline = Color(0xFF2D2410), outlineVariant = Color(0xFF1F1808),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = GoldPrimary.copy(alpha = 0.3f)
)

@Composable
private fun goldLight(): ColorScheme = lightColorScheme(
    primary = GoldPrimary, onPrimary = Color.White,
    primaryContainer = GoldPrimary.copy(alpha = 0.1f), onPrimaryContainer = Color(0xFF78350F),
    secondary = GoldSecondary, onSecondary = Color.White,
    tertiary = GoldTertiary, onTertiary = Color.White,
    background = GoldBackgroundLight, onBackground = Color(0xFF78350F),
    surface = GoldSurfaceLight, onSurface = Color(0xFF78350F),
    surfaceVariant = Color(0xFFFEF3C7), onSurfaceVariant = Color(0xFF92400E),
    outline = Color(0xFFF0DCA0), outlineVariant = Color(0xFFF5E8C0),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = GoldPrimary.copy(alpha = 0.3f)
)

/* ==================================================================
 *  Marron scheme — Red/Brown
 * ================================================================== */
@Composable
private fun marronDark(): ColorScheme = darkColorScheme(
    primary = MarronPrimary, onPrimary = Color.White,
    primaryContainer = MarronPrimary.copy(alpha = 0.2f), onPrimaryContainer = MarronPrimary,
    secondary = MarronSecondary, onSecondary = Color.White,
    tertiary = MarronTertiary, onTertiary = Color.White,
    background = MarronBackgroundDark, onBackground = Color(0xFFFEF2F2),
    surface = MarronSurfaceDark, onSurface = Color(0xFFFEF2F2),
    surfaceVariant = Color(0xFF1A0808), onSurfaceVariant = Color(0xFFFCA5A5),
    outline = Color(0xFF2D1212), outlineVariant = Color(0xFF1F0A0A),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = MarronPrimary.copy(alpha = 0.3f)
)

@Composable
private fun marronLight(): ColorScheme = lightColorScheme(
    primary = MarronPrimary, onPrimary = Color.White,
    primaryContainer = MarronPrimary.copy(alpha = 0.1f), onPrimaryContainer = Color(0xFF7F1D1D),
    secondary = MarronSecondary, onSecondary = Color.White,
    tertiary = MarronTertiary, onTertiary = Color.White,
    background = MarronBackgroundLight, onBackground = Color(0xFF7F1D1D),
    surface = MarronSurfaceLight, onSurface = Color(0xFF7F1D1D),
    surfaceVariant = Color(0xFFFEE2E2), onSurfaceVariant = Color(0xFF991B1B),
    outline = Color(0xFFF0C0C0), outlineVariant = Color(0xFFF5D0D0),
    error = Color(0xFFEF4444), onError = Color.White,
    surfaceTint = MarronPrimary.copy(alpha = 0.3f)
)

/* ==================================================================
 *  Scheme resolution
 * ================================================================== */
@Composable
private fun resolveScheme(darkTheme: Boolean, style: ThemeStyle, dynamicColor: Boolean, useDeepDark: Boolean): ColorScheme {
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    return when (style) {
        ThemeStyle.Forest -> if (darkTheme) forestDark() else forestLight()
        ThemeStyle.Ocean -> if (darkTheme) oceanDark() else oceanLight()
        ThemeStyle.Gold -> if (darkTheme) goldDark() else goldLight()
        ThemeStyle.Marron -> if (darkTheme) marronDark() else marronLight()
        ThemeStyle.Vibrant -> if (darkTheme) xmlVibrantDark() else xmlVibrantLight()
        ThemeStyle.Deep -> {
            if (darkTheme && useDeepDark) {
                val primary = colorResource(R.color.modern_primary)
                val secondary = colorResource(R.color.modern_secondary)
                val accent = colorResource(R.color.modern_accent)
                val onBg = colorResource(R.color.color_on_background)
                val onSurface = colorResource(R.color.color_on_surface)
                val onSurfaceVariant = colorResource(R.color.color_on_surface_variant)
                darkColorScheme(
                    primary = primary, onPrimary = Color.White,
                    primaryContainer = primary.copy(alpha = 0.15f), onPrimaryContainer = primary,
                    secondary = secondary, onSecondary = Color.White,
                    tertiary = accent, onTertiary = Color.White,
                    background = Color(0xFF000000), onBackground = onBg,
                    surface = Color(0xFF0A0A0A), onSurface = onSurface,
                    surfaceVariant = Color(0xFF141414), onSurfaceVariant = onSurfaceVariant,
                    outline = Color(0xFF1C1C1E), outlineVariant = Color(0xFF141414),
                    surfaceTint = primary.copy(alpha = 0.3f),
                    error = Color(0xFFEF4444), onError = Color.White
                )
            } else if (darkTheme) xmlElegantDark() else xmlElegantLight()
        }
        else -> if (darkTheme) xmlElegantDark() else xmlElegantLight()
    }
}

/* ==================================================================
 *  AudioPlayerTheme — main entry point, XML-driven
 * ================================================================== */
@Composable
fun AudioPlayerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    style: ThemeStyle = ThemeStyle.Elegant,
    dynamicColor: Boolean = true,
    useDeepDark: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = resolveScheme(darkTheme, style, dynamicColor, useDeepDark)
    val shapes = provideShapeTokens()
    val anims = provideAnimTokens()
    val elevations = provideElevationTokens()
    val spacings = provideSpacingTokens()
    val tokens = AppThemeTokens(shapes, anims, elevations, spacings)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    ProvideThemeConfig(ThemeConfig(style = style, dynamicColor = dynamicColor, useDeepDark = useDeepDark)) {
        CompositionLocalProvider(LocalAppTokens provides tokens) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = Typography,
                content = content
            )
        }
    }
}
