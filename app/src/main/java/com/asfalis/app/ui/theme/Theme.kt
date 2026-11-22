package com.asfalis.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Asfalis is designed primarily as a bright, sky-blue-on-white premium experience.
// A dark navy variant is kept available but light is the brand default.
private val AsfalisLightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = SkyBlueOnPrimary,
    primaryContainer = SkyBlueSoft,
    onPrimaryContainer = TextPrimary,
    secondary = SkyBluePrimaryVariant,
    onSecondary = White,
    secondaryContainer = SkyBlueSoft,
    onSecondaryContainer = SkyBluePrimary,
    tertiary = SkyBluePrimaryVariant,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SkyBlueSoft,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    error = StatusCriticalRed,
    onError = White
)

private val AsfalisDarkColorScheme = darkColorScheme(
    primary = SkyBluePrimary,
    onPrimary = SkyBlueOnPrimary,
    primaryContainer = NavySurfaceElevated,
    onPrimaryContainer = White,
    secondary = SkyBluePrimaryVariant,
    background = NavyBackground,
    onBackground = SoftGrayLight,
    surface = NavySurface,
    onSurface = SoftGrayLight,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = SoftGray,
    error = StatusCriticalRed,
    onError = White
)

@Composable
fun AsfalisTheme(
    // Asfalis opens in its bright, sky-blue brand theme by default.
    // A user-facing dark-mode toggle can be added in Settings in a later phase.
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AsfalisDarkColorScheme else AsfalisLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AsfalisTypography,
        content = content
    )
}
