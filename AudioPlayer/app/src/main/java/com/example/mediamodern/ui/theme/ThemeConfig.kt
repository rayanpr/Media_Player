package com.example.mediamodern.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

enum class ThemeStyle {
    Elegant,
    Vibrant,
    Deep,
    Forest,
    Ocean,
    Gold,
    Marron
}

val ThemeStyle.displayName: String get() = when (this) {
    ThemeStyle.Elegant -> "Élégant"
    ThemeStyle.Vibrant -> "Vibrant"
    ThemeStyle.Deep -> "Profond"
    ThemeStyle.Forest -> "Forêt"
    ThemeStyle.Ocean -> "Océan"
    ThemeStyle.Gold -> "Or"
    ThemeStyle.Marron -> "Marron"
}

data class ThemeConfig(
    val style: ThemeStyle = ThemeStyle.Elegant,
    val dynamicColor: Boolean = true,
    val useDeepDark: Boolean = true,
    val contrast: Float = 0f
)

val LocalThemeConfig = staticCompositionLocalOf { ThemeConfig() }

@Composable
fun ProvideThemeConfig(config: ThemeConfig, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalThemeConfig provides config, content = content)
}
