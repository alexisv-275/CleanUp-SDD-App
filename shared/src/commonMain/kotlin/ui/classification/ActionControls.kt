package ui.classification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors

@Composable
fun ActionControls(
    canUndo: Boolean,
    isAnimating: Boolean,
    onUndoClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onKeepClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme
    val actionsEnabled = !isAnimating
    val undoEnabled = canUndo && !isAnimating

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onUndoClick,
            enabled = undoEnabled,
            modifier = Modifier
                .size(52.dp)
                .alpha(if (undoEnabled) 1f else 0.38f),
            shape = CircleShape,
            color = extendedColors.surfaceContainerHigh,
            border = BorderStroke(1.dp, extendedColors.outlineVariant),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Undo",
                tint = colorScheme.onSurface,
                modifier = Modifier.padding(14.dp),
            )
        }

        Surface(
            onClick = onDeleteClick,
            enabled = actionsEnabled,
            modifier = Modifier
                .size(66.dp)
                .alpha(if (actionsEnabled) 1f else 0.55f),
            shape = CircleShape,
            color = extendedColors.trashContainer,
            border = BorderStroke(1.5.dp, extendedColors.trash),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Move to trash",
                tint = extendedColors.trash,
                modifier = Modifier.padding(18.dp),
            )
        }

        Surface(
            onClick = onKeepClick,
            enabled = actionsEnabled,
            modifier = Modifier
                .size(66.dp)
                .alpha(if (actionsEnabled) 1f else 0.55f),
            shape = CircleShape,
            color = extendedColors.keepContainer,
            border = BorderStroke(1.5.dp, extendedColors.keep),
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Keep photo",
                tint = extendedColors.keep,
                modifier = Modifier.padding(18.dp),
            )
        }
    }
}

@Preview
@Composable
private fun ActionControlsPreview() {
    CleanUpTheme {
        ActionControls(
            canUndo = true,
            isAnimating = false,
            onUndoClick = {},
            onDeleteClick = {},
            onKeepClick = {},
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
        )
    }
}
