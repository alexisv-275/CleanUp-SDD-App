package ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CleanUpExtendedColors(
    val primaryAccent: Color = ObsidianPrimaryAccent,
    val keep: Color = ObsidianKeep,
    val onKeep: Color = ObsidianOnKeep,
    val keepContainer: Color = ObsidianKeepContainer,
    val onKeepContainer: Color = ObsidianOnKeepContainer,
    val trash: Color = ObsidianTrash,
    val onTrash: Color = ObsidianOnTrash,
    val trashContainer: Color = ObsidianTrashContainer,
    val onTrashContainer: Color = ObsidianOnTrashContainer,
    val surfaceLowest: Color = ObsidianSurfaceLowest,
    val surfaceLow: Color = ObsidianSurfaceLow,
    val surfaceContainer: Color = ObsidianSurfaceContainer,
    val surfaceContainerHigh: Color = ObsidianSurfaceContainerHigh,
    val outlineVariant: Color = ObsidianOutlineVariant,
)

val LocalCleanUpColors = staticCompositionLocalOf { CleanUpExtendedColors() }

private val ObsidianVioletColorScheme = darkColorScheme(
    primary = ObsidianPrimary,
    onPrimary = ObsidianOnPrimary,
    primaryContainer = ObsidianPrimaryContainer,
    onPrimaryContainer = ObsidianOnPrimaryContainer,
    secondary = ObsidianSecondary,
    onSecondary = ObsidianOnSecondary,
    secondaryContainer = ObsidianSecondaryContainer,
    onSecondaryContainer = ObsidianOnSecondaryContainer,
    background = ObsidianBackground,
    onBackground = ObsidianOnBackground,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLowest = ObsidianSurfaceLowest,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    error = ObsidianTrash,
    onError = ObsidianOnTrash,
    errorContainer = ObsidianTrashContainer,
    onErrorContainer = ObsidianOnTrashContainer,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    scrim = ObsidianScrim,
)

@Composable
fun CleanUpTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalCleanUpColors provides CleanUpExtendedColors(),
    ) {
        MaterialTheme(
            colorScheme = ObsidianVioletColorScheme,
            typography = CleanUpTypography,
            shapes = CleanUpShapes,
            content = content,
        )
    }
}
