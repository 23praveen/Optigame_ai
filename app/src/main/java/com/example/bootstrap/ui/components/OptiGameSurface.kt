package com.example.bootstrap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.bootstrap.ui.theme.DarkSurface1
import com.example.bootstrap.ui.theme.DarkSurface2
import com.example.bootstrap.ui.theme.LocalOptiGameGradients
import com.example.bootstrap.ui.theme.OptiGameShapes

enum class OptiGameSurfaceVariant {
    DEFAULT,
    GRADIENT,
    NEON_BORDER,
}

@Composable
fun OptiGameSurface(
    modifier: Modifier = Modifier,
    shape: Shape = OptiGameShapes.medium,
    elevation: Dp = 0.dp,
    color: Color = Color.Transparent,
    contentColor: Color = Color.Transparent,
    variant: OptiGameSurfaceVariant = OptiGameSurfaceVariant.DEFAULT,
    borderColor: Color = Color.Transparent,
    borderWidth: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val gradients = LocalOptiGameGradients.current

    Surface(
        modifier = modifier,
        shape = shape,
        tonalElevation = elevation,
        color = color,
        contentColor = contentColor,
    ) {
        when (variant) {
            OptiGameSurfaceVariant.DEFAULT -> {
                Box(content = content)
            }
            OptiGameSurfaceVariant.GRADIENT -> {
                Box(
                    modifier = Modifier
                        .background(gradients.darkSurface, shape = shape),
                    content = content,
                )
            }
            OptiGameSurfaceVariant.NEON_BORDER -> {
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(borderColor, borderColor.copy(alpha = 0.3f)),
                            ),
                            shape = shape,
                        )
                        .background(
                            color = if (color == Color.Transparent) DarkSurface1 else color,
                            shape = shape,
                        ),
                    content = content,
                )
            }
        }
    }
}
