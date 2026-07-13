package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CyberGreen,
    secondary = CyberViolet,
    tertiary = CoralPink,
    background = DeepMidnight,
    surface = ObsidianNavy,
    onPrimary = PitchBlack,
    onSecondary = IceWhite,
    onTertiary = IceWhite,
    onBackground = IceWhite,
    onSurface = IceWhite
)

private val LightColorScheme = lightColorScheme(
    primary = CyberViolet,
    secondary = CyberGreen,
    tertiary = CoralPink,
    background = IceWhite,
    surface = CosmicSlate,
    onPrimary = IceWhite,
    onSecondary = PitchBlack,
    onBackground = PitchBlack,
    onSurface = PitchBlack
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force premium dark theme by default
    dynamicColor: Boolean = false, // Disable dynamic colors to preserve our brand identity
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
