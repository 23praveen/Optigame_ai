package com.example.bootstrap.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class OptiGameSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
)

@Immutable
data class OptiGameGradients(
    val neonPrimary: Brush,
    val neonSecondary: Brush,
    val darkSurface: Brush,
)

fun createOptiGameGradients(isDarkMode: Boolean): OptiGameGradients {
    return if (isDarkMode) {
        OptiGameGradients(
            neonPrimary = Brush.linearGradient(
                colors = listOf(NeonCyan, NeonMagenta),
            ),
            neonSecondary = Brush.linearGradient(
                colors = listOf(NeonPurple, NeonPink),
            ),
            darkSurface = Brush.linearGradient(
                colors = listOf(DarkSurface1, DarkSurface2),
            ),
        )
    } else {
        OptiGameGradients(
            neonPrimary = Brush.linearGradient(
                colors = listOf(NeonCyanLight, NeonMagentaLight),
            ),
            neonSecondary = Brush.linearGradient(
                colors = listOf(NeonPurpleLight, NeonPinkLight),
            ),
            darkSurface = Brush.linearGradient(
                colors = listOf(LightSurface1, LightSurface2),
            ),
        )
    }
}

val LocalOptiGameSpacing = staticCompositionLocalOf {
    OptiGameSpacing()
}

val LocalOptiGameGradients = staticCompositionLocalOf {
    createOptiGameGradients(isDarkMode = true)
}
