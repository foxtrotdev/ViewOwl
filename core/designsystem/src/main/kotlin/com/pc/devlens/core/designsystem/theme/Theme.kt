package com.pc.devlens.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DevLensColorScheme = darkColorScheme(
    primary = DevLensPrimary,
    onPrimary = DevLensBackground,
    secondary = DevLensSecondary,
    onSecondary = DevLensBackground,
    tertiary = DevLensTertiary,
    onTertiary = DevLensBackground,
    background = DevLensBackground,
    onBackground = DevLensOnSurface,
    surface = DevLensSurface,
    onSurface = DevLensOnSurface,
    surfaceVariant = DevLensSurfaceHigh,
    onSurfaceVariant = DevLensMuted,
    error = DevLensError,
    onError = DevLensBackground,
    outline = DevLensOutline,
)

@Composable
fun DevLensTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DevLensColorScheme,
        typography = DevLensTypography,
        content = content,
    )
}
