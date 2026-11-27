package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AetherAmoledColorScheme = darkColorScheme(
    primary = AetherInk.White,
    onPrimary = AetherInk.Black,
    primaryContainer = AetherInk.Coal,
    onPrimaryContainer = AetherInk.White,
    secondary = AetherInk.BraveFlame,
    onSecondary = AetherInk.Black,
    secondaryContainer = AetherInk.Charcoal,
    onSecondaryContainer = AetherInk.OffWhite,
    tertiary = AetherInk.Teal,
    onTertiary = AetherInk.Black,
    tertiaryContainer = AetherInk.Charcoal,
    onTertiaryContainer = AetherInk.Teal,
    error = AetherInk.Signal,
    onError = AetherInk.White,
    background = AetherInk.Black,
    onBackground = AetherInk.White,
    surface = AetherInk.Charcoal,
    onSurface = AetherInk.OffWhite,
    surfaceVariant = AetherInk.Coal,
    onSurfaceVariant = AetherInk.Grey,
    outline = AetherInk.Hairline,
    outlineVariant = AetherInk.Edge
)

@Composable
fun BraveTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Pure AMOLED Black AETHER aesthetic across all surfaces
    MaterialTheme(
        colorScheme = AetherAmoledColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    BraveTheme(darkTheme = true, dynamicColor = false, content = content)
}
