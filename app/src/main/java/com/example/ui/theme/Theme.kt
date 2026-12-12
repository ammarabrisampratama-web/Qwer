package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalCyberPalette = staticCompositionLocalOf { DarkCyberPalette }

object CyberTheme {
    val colors: CyberPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalCyberPalette.current
}

private val QwerDarkColorScheme = darkColorScheme(
    primary = DarkCyberPalette.emerald,
    onPrimary = DarkCyberPalette.onAccent,
    primaryContainer = DarkCyberPalette.emeraldDim,
    onPrimaryContainer = DarkCyberPalette.emerald,
    secondary = DarkCyberPalette.cyan,
    onSecondary = DarkCyberPalette.onAccent,
    secondaryContainer = DarkCyberPalette.cyanDim,
    onSecondaryContainer = DarkCyberPalette.cyan,
    tertiary = DarkCyberPalette.med,
    onTertiary = DarkCyberPalette.onAccent,
    background = DarkCyberPalette.voidBg,
    onBackground = DarkCyberPalette.textPrimary,
    surface = DarkCyberPalette.surface,
    onSurface = DarkCyberPalette.textPrimary,
    surfaceVariant = DarkCyberPalette.elevated,
    onSurfaceVariant = DarkCyberPalette.textSecondary,
    outline = DarkCyberPalette.border,
    outlineVariant = DarkCyberPalette.border.copy(alpha = 0.55f),
    error = DarkCyberPalette.crit,
    onError = DarkCyberPalette.onAccent
)

private val QwerLightColorScheme = lightColorScheme(
    primary = LightCyberPalette.emerald,
    onPrimary = LightCyberPalette.onAccent,
    primaryContainer = LightCyberPalette.emeraldDim,
    onPrimaryContainer = LightCyberPalette.emerald,
    secondary = LightCyberPalette.cyan,
    onSecondary = LightCyberPalette.onAccent,
    secondaryContainer = LightCyberPalette.cyanDim,
    onSecondaryContainer = LightCyberPalette.cyan,
    tertiary = LightCyberPalette.med,
    onTertiary = LightCyberPalette.onAccent,
    background = LightCyberPalette.voidBg,
    onBackground = LightCyberPalette.textPrimary,
    surface = LightCyberPalette.surface,
    onSurface = LightCyberPalette.textPrimary,
    surfaceVariant = LightCyberPalette.elevated,
    onSurfaceVariant = LightCyberPalette.textSecondary,
    outline = LightCyberPalette.border,
    outlineVariant = LightCyberPalette.border.copy(alpha = 0.7f),
    error = LightCyberPalette.crit,
    onError = LightCyberPalette.onAccent
)

val QwerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun QwerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkCyberPalette else LightCyberPalette
    val colorScheme = if (darkTheme) QwerDarkColorScheme else QwerLightColorScheme

    CompositionLocalProvider(LocalCyberPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QwerTypography,
            shapes = QwerShapes,
            content = content
        )
    }
}
