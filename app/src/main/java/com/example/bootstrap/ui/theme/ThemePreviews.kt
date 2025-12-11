package com.example.bootstrap.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bootstrap.ui.components.OptiGameSurface
import com.example.bootstrap.ui.components.OptiGameSurfaceVariant
import com.example.bootstrap.ui.components.PrimaryButton
import com.example.bootstrap.ui.components.SecondaryButton
import com.example.bootstrap.ui.components.TertiaryButton

@Composable
fun ThemePreviewContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            text = "OptiGame Theme Showcase",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )

        Text(
            text = "Colors & Surfaces",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OptiGameSurface(
                modifier = Modifier
                    .weight(1f)
                    .background(NeonCyan)
                    .padding(16.dp),
            ) {
                Text("Cyan", color = MaterialTheme.colorScheme.onPrimary)
            }
            OptiGameSurface(
                modifier = Modifier
                    .weight(1f)
                    .background(NeonMagenta)
                    .padding(16.dp),
            ) {
                Text("Magenta", color = MaterialTheme.colorScheme.onPrimary)
            }
            OptiGameSurface(
                modifier = Modifier
                    .weight(1f)
                    .background(NeonGreen)
                    .padding(16.dp),
            ) {
                Text("Green", color = MaterialTheme.colorScheme.onPrimary)
            }
        }

        Text(
            text = "Surface Variants",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        OptiGameSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            variant = OptiGameSurfaceVariant.DEFAULT,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Text("Default Surface", style = MaterialTheme.typography.titleMedium)
                Text("This is a standard surface", style = MaterialTheme.typography.bodySmall)
            }
        }

        OptiGameSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            variant = OptiGameSurfaceVariant.GRADIENT,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Text("Gradient Surface", style = MaterialTheme.typography.titleMedium)
                Text("This is a gradient surface", style = MaterialTheme.typography.bodySmall)
            }
        }

        OptiGameSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            variant = OptiGameSurfaceVariant.NEON_BORDER,
            borderColor = NeonCyan,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Text("Neon Border Surface", style = MaterialTheme.typography.titleMedium)
                Text("This has a neon border", style = MaterialTheme.typography.bodySmall)
            }
        }

        Text(
            text = "Buttons",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimaryButton(
                text = "Primary Button",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
            SecondaryButton(
                text = "Secondary Button",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
            TertiaryButton(
                text = "Tertiary Button",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Text(
            text = "Typography",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Display Large", style = MaterialTheme.typography.displayLarge)
            Text("Headline Large", style = MaterialTheme.typography.headlineLarge)
            Text("Title Large", style = MaterialTheme.typography.titleLarge)
            Text("Body Large", style = MaterialTheme.typography.bodyLarge)
            Text("Label Large", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(name = "Dark Mode", showBackground = true)
@Composable
fun ThemePreviewDark() {
    OptiGameTheme(useDarkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            ThemePreviewContent()
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
fun ThemePreviewLight() {
    OptiGameTheme(useDarkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            ThemePreviewContent()
        }
    }
}

@Preview(name = "Buttons - Dark", showBackground = true)
@Composable
fun ButtonPreviewDark() {
    OptiGameTheme(useDarkTheme = true) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PrimaryButton(
                    text = "Primary Action",
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Preview(name = "Buttons - Light", showBackground = true)
@Composable
fun ButtonPreviewLight() {
    OptiGameTheme(useDarkTheme = false) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PrimaryButton(
                    text = "Primary Action",
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Preview(name = "Surfaces - Dark", showBackground = true)
@Composable
fun SurfacePreviewDark() {
    OptiGameTheme(useDarkTheme = true) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OptiGameSurface(
                    modifier = Modifier.fillMaxWidth(),
                    variant = OptiGameSurfaceVariant.DEFAULT,
                ) {
                    Text("Default", modifier = Modifier.padding(16.dp))
                }
                OptiGameSurface(
                    modifier = Modifier.fillMaxWidth(),
                    variant = OptiGameSurfaceVariant.GRADIENT,
                ) {
                    Text("Gradient", modifier = Modifier.padding(16.dp))
                }
                OptiGameSurface(
                    modifier = Modifier.fillMaxWidth(),
                    variant = OptiGameSurfaceVariant.NEON_BORDER,
                    borderColor = NeonCyan,
                ) {
                    Text("Neon Border", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Preview(name = "Surfaces - Light", showBackground = true)
@Composable
fun SurfacePreviewLight() {
    OptiGameTheme(useDarkTheme = false) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OptiGameSurface(
                    modifier = Modifier.fillMaxWidth(),
                    variant = OptiGameSurfaceVariant.DEFAULT,
                ) {
                    Text("Default", modifier = Modifier.padding(16.dp))
                }
                OptiGameSurface(
                    modifier = Modifier.fillMaxWidth(),
                    variant = OptiGameSurfaceVariant.GRADIENT,
                ) {
                    Text("Gradient", modifier = Modifier.padding(16.dp))
                }
                OptiGameSurface(
                    modifier = Modifier.fillMaxWidth(),
                    variant = OptiGameSurfaceVariant.NEON_BORDER,
                    borderColor = NeonCyanLight,
                ) {
                    Text("Neon Border", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
