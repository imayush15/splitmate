package com.ayush.splitmate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = MintAccent,
    secondary = SlateAccent,
    tertiary = CoralAccent,
    background = NightBackground,
    surface = NightSurface,
    onPrimary = NightBackground,
    onSecondary = Snow,
    onTertiary = NightBackground,
    onBackground = Snow,
    onSurface = Snow
)

private val LightColorScheme = lightColorScheme(
    primary = MintPrimary,
    secondary = SlateAccent,
    tertiary = CoralAccent,
    background = SandBackground,
    surface = Snow,
    onPrimary = Snow,
    onSecondary = Snow,
    onTertiary = NightBackground,
    onBackground = NightBackground,
    onSurface = NightBackground
)

@Composable
fun SplitMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = SplitMateTypography,
        content = content
    )
}
