package eu.mokrzycki.viewowl.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.colorResource
import eu.mokrzycki.viewowl.core.designsystem.R

@Composable
fun ViewOwlTheme(content: @Composable () -> Unit) {
    val black = colorResource(R.color.viewowl_black)
    val navy = colorResource(R.color.viewowl_navy)
    val amber = colorResource(R.color.viewowl_amber)
    val gray = colorResource(R.color.viewowl_gray)
    val white = colorResource(R.color.viewowl_white)
    val colors = remember(black, navy, amber, gray, white) {
        val raisedSurface = gray.copy(alpha = 0.08f).compositeOver(navy)
        darkColorScheme(
            primary = amber,
            onPrimary = black,
            primaryContainer = amber.copy(alpha = 0.16f).compositeOver(navy),
            onPrimaryContainer = amber,
            inversePrimary = navy,
            secondary = white,
            onSecondary = navy,
            secondaryContainer = raisedSurface,
            onSecondaryContainer = white,
            tertiary = gray,
            onTertiary = navy,
            tertiaryContainer = raisedSurface,
            onTertiaryContainer = gray,
            background = black,
            onBackground = white,
            surface = navy,
            onSurface = white,
            surfaceVariant = raisedSurface,
            onSurfaceVariant = gray,
            surfaceTint = amber,
            surfaceDim = black,
            surfaceBright = raisedSurface,
            surfaceContainerLowest = black,
            surfaceContainerLow = navy,
            surfaceContainer = navy,
            surfaceContainerHigh = raisedSurface,
            surfaceContainerHighest = raisedSurface,
            inverseSurface = gray,
            inverseOnSurface = navy,
            error = amber,
            onError = black,
            errorContainer = raisedSurface,
            onErrorContainer = amber,
            outline = gray.copy(alpha = 0.52f).compositeOver(navy),
            outlineVariant = gray.copy(alpha = 0.24f).compositeOver(navy),
            scrim = black,
        )
    }

    MaterialTheme(
        colorScheme = colors,
        typography = ViewOwlTypography,
        content = content,
    )
}

/**
 * Accent for measuring lines, deliberately different from the amber selection
 * outline so a measurement never reads as another selected element.
 */
val measureColor: Color
    @Composable get() = colorResource(R.color.viewowl_measure)
