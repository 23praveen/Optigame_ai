# OptiGame Theme Structure

## Overview

The OptiGameTheme is a comprehensive Material3-based theming system designed with gaming aesthetics in mind. It features neon-inspired color palettes, dark surfaces, and custom theme tokens for spacing and gradient backgrounds.

## Architecture

### Color System (`ui/theme/Color.kt`)

The theme includes two color palettes:

#### Dark Mode Colors
- **Neon Accents**: Cyan, Magenta, Green, Purple, Pink, Orange, Yellow
- **Surfaces**: DarkSurface0 (darkest), DarkSurface1, DarkSurface2, DarkSurface3
- **Text**: DarkText (light text for dark backgrounds)

#### Light Mode Colors
- **Neon Accents (toned)**: Lighter variants of neon colors for light backgrounds
- **Surfaces**: LightSurface0 (lightest) through LightSurface3
- **Text**: LightText (dark text for light backgrounds)

### Typography (`ui/theme/Type.kt`)

Complete Material3 typography scale including:
- Display sizes (Large, Medium, Small)
- Headline sizes (Large, Medium, Small)
- Title sizes (Large, Medium, Small)
- Body sizes (Large, Medium, Small)
- Label sizes (Large, Medium, Small)

### Shapes (`ui/theme/Shape.kt`)

OptiGameShapes provides Material3 shape definitions with rounded corners:
- Extra Small: 4dp
- Small: 8dp
- Medium: 12dp
- Large: 16dp
- Extra Large: 28dp

### Theme Tokens (`ui/theme/ThemeTokens.kt`)

#### Spacing Tokens
Custom spacing scale accessible via `LocalOptiGameSpacing`:
- xs: 4dp
- sm: 8dp
- md: 12dp
- lg: 16dp
- xl: 24dp
- xxl: 32dp
- xxxl: 48dp

#### Gradient Tokens
Custom gradient backgrounds via `LocalOptiGameGradients`:
- `neonPrimary`: Cyan-to-Magenta gradient
- `neonSecondary`: Purple-to-Pink gradient
- `darkSurface`: Surface background gradient

### Main Theme (`ui/theme/OptiGameTheme.kt`)

The `OptiGameTheme` composable wraps Material3's MaterialTheme and applies:
- Gaming-inspired color schemes
- OptiGame shape definitions
- Custom typography
- Composition locals for spacing and gradients

**Usage:**
```kotlin
OptiGameTheme(useDarkTheme = isSystemInDarkTheme()) {
    // Your app content
}
```

## Reusable Components

### OptiGameSurface (`ui/components/OptiGameSurface.kt`)

A customizable surface component with multiple variants:

#### Variants
- **DEFAULT**: Standard surface
- **GRADIENT**: Surface with gradient background
- **NEON_BORDER**: Surface with neon-colored border

**Usage:**
```kotlin
OptiGameSurface(
    variant = OptiGameSurfaceVariant.GRADIENT,
    modifier = Modifier.fillMaxWidth()
) {
    Text("Content here")
}
```

### Button Components (`ui/components/PrimaryButton.kt`)

Three button styles available:

#### PrimaryButton
Main action button with neon cyan background
```kotlin
PrimaryButton(
    text = "Action",
    onClick = { /* ... */ },
    modifier = Modifier.fillMaxWidth()
)
```

#### SecondaryButton
Outlined button with neon cyan text
```kotlin
SecondaryButton(
    text = "Secondary",
    onClick = { /* ... */ },
    modifier = Modifier.fillMaxWidth()
)
```

#### TertiaryButton
Text-only button with neon cyan text
```kotlin
TertiaryButton(
    text = "Tertiary",
    onClick = { /* ... */ },
    modifier = Modifier.fillMaxWidth()
)
```

## Preview System

### Theme Previews (`ui/theme/ThemePreviews.kt`)

Multiple preview composables showcase the theme:

- **ThemePreviewDark/Light**: Full theme showcase with all components
- **ButtonPreviewDark/Light**: Button component previews
- **SurfacePreviewDark/Light**: Surface variant previews

All previews include both dark and light mode variants.

## Usage in Activities

### Setting Content with OptiGameTheme

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OptiGameTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavHost()
                }
            }
        }
    }
}
```

## Accessing Theme Values

### Using Material Theme Colors
```kotlin
Text(
    text = "Themed text",
    color = MaterialTheme.colorScheme.primary
)
```

### Using Custom Theme Tokens
```kotlin
val spacing = LocalOptiGameSpacing.current
val gradients = LocalOptiGameGradients.current

Box(
    modifier = Modifier.padding(spacing.lg)
)
```

## Color Reference

### Neon Colors (Dark Mode)
- NeonCyan: #00D9FF
- NeonMagenta: #FF00FF
- NeonGreen: #39FF14
- NeonPurple: #9D00FF
- NeonPink: #FF10F0
- NeonOrange: #FF6600
- NeonYellow: #FFFF00

### Dark Surfaces
- DarkSurface0: #0A0E27 (darkest)
- DarkSurface1: #131B2F
- DarkSurface2: #1A2332
- DarkSurface3: #242D3F

## Customization

To customize colors, shapes, or spacing:

1. **Colors**: Edit values in `Color.kt`
2. **Shapes**: Modify `OptiGameShapes` in `Shape.kt`
3. **Spacing**: Update `OptiGameSpacing` in `ThemeTokens.kt`
4. **Typography**: Adjust text styles in `Type.kt`

All changes will automatically propagate through the theme system via the OptiGameTheme composable.
