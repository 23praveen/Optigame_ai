package com.example.bootstrap.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val OptiGameDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DarkSurface0,
    primaryContainer = NeonCyan.copy(alpha = 0.1f),
    onPrimaryContainer = NeonCyan,
    secondary = NeonMagenta,
    onSecondary = DarkSurface0,
    secondaryContainer = NeonMagenta.copy(alpha = 0.1f),
    onSecondaryContainer = NeonMagenta,
    tertiary = NeonGreen,
    onTertiary = DarkSurface0,
    tertiaryContainer = NeonGreen.copy(alpha = 0.1f),
    onTertiaryContainer = NeonGreen,
    error = Color(0xFFFF4444),
    onError = DarkSurface0,
    errorContainer = Color(0xFFFF4444).copy(alpha = 0.1f),
    onErrorContainer = Color(0xFFFF4444),
    background = DarkSurface0,
    onBackground = DarkText,
    surface = DarkSurface1,
    onSurface = DarkText,
    surfaceVariant = DarkSurface2,
    onSurfaceVariant = DarkText.copy(alpha = 0.7f),
    outline = NeonCyan.copy(alpha = 0.3f),
    outlineVariant = NeonCyan.copy(alpha = 0.2f),
    scrim = Color(0xFF000000),
)

private val OptiGameLightColorScheme = lightColorScheme(
    primary = NeonCyanLight,
    onPrimary = LightText,
    primaryContainer = NeonCyanLight.copy(alpha = 0.1f),
    onPrimaryContainer = NeonCyanLight,
    secondary = NeonMagentaLight,
    onSecondary = LightText,
    secondaryContainer = NeonMagentaLight.copy(alpha = 0.1f),
    onSecondaryContainer = NeonMagentaLight,
    tertiary = NeonGreenLight,
    onTertiary = LightText,
    tertiaryContainer = NeonGreenLight.copy(alpha = 0.1f),
    onTertiaryContainer = NeonGreenLight,
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410E0B),
    background = LightSurface0,
    onBackground = LightText,
    surface = LightSurface1,
    onSurface = LightText,
    surfaceVariant = LightSurface2,
    onSurfaceVariant = LightText.copy(alpha = 0.7f),
    outline = NeonCyanLight.copy(alpha = 0.3f),
    outlineVariant = NeonCyanLight.copy(alpha = 0.2f),
    scrim = Color(0xFF000000),
)

@Composable
fun OptiGameTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (useDarkTheme) OptiGameDarkColorScheme else OptiGameLightColorScheme
    val spacing = OptiGameSpacing()
    val gradients = createOptiGameGradients(isDarkMode = useDarkTheme)

    CompositionLocalProvider(
        LocalOptiGameSpacing provides spacing,
        LocalOptiGameGradients provides gradients,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = OptiGameShapes,
            typography = Typography,
            content = content,
        )
    }
}
