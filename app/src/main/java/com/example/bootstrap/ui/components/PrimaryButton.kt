package com.example.bootstrap.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.example.bootstrap.ui.theme.DarkSurface0
import com.example.bootstrap.ui.theme.NeonCyan
import com.example.bootstrap.ui.theme.NeonCyanLight
import com.example.bootstrap.ui.theme.OptiGameShapes

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !isLoading,
        shape = OptiGameShapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = NeonCyan,
            contentColor = DarkSurface0,
            disabledContainerColor = NeonCyan.copy(alpha = 0.5f),
            disabledContentColor = DarkSurface0.copy(alpha = 0.5f),
        ),
        contentPadding = contentPadding,
        interactionSource = remember { MutableInteractionSource() },
    ) {
        if (isLoading) {
            Text("Loading...", style = textStyle)
        } else {
            Text(text, style = textStyle)
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = OptiGameShapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = NeonCyan,
        ),
        border = ButtonDefaults.outlinedButtonBorder,
        contentPadding = contentPadding,
        interactionSource = remember { MutableInteractionSource() },
    ) {
        Text(text, style = textStyle)
    }
}

@Composable
fun TertiaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = OptiGameShapes.medium,
        colors = ButtonDefaults.textButtonColors(
            contentColor = NeonCyan,
        ),
        contentPadding = contentPadding,
        interactionSource = remember { MutableInteractionSource() },
    ) {
        Text(text, style = textStyle)
    }
}
