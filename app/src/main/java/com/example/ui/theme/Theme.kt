package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RootBoxDarkColorScheme = darkColorScheme(
    primary = MatrixEmerald,
    onPrimary = Color(0xFF04140B),
    primaryContainer = Color(0xFF0A3D24),
    onPrimaryContainer = MatrixEmerald,
    secondary = ElectricCyan,
    onSecondary = Color(0xFF03181F),
    secondaryContainer = Color(0xFF0B2F3D),
    onSecondaryContainer = ElectricCyan,
    tertiary = AmberBoost,
    onTertiary = Color(0xFF1A1200),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    error = CoralAlert,
    onError = Color.White
)

@Composable
fun RootBoxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RootBoxDarkColorScheme,
        typography = RootBoxTypography,
        content = content
    )
}
