package ui.classification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ui.theme.CleanUpSpacing
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors

@Composable
fun TrashCounterBar(
    trashCount: Int,
    onOpenTrash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme
    val isEnabled = trashCount > 0
    var cumulativeDragY by remember { mutableFloatStateOf(0f) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = CleanUpSpacing.pageMargin, vertical = 10.dp)
            .pointerInput(isEnabled) {
                if (!isEnabled) return@pointerInput
                detectVerticalDragGestures(
                    onDragStart = { cumulativeDragY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        cumulativeDragY += dragAmount
                        if (cumulativeDragY < -36f) {
                            cumulativeDragY = 0f
                            onOpenTrash()
                        }
                    },
                    onDragEnd = { cumulativeDragY = 0f },
                    onDragCancel = { cumulativeDragY = 0f },
                )
            },
        shape = RoundedCornerShape(20.dp),
        color = extendedColors.surfaceContainer,
        border = BorderStroke(1.dp, extendedColors.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .background(
                        color = if (isEnabled) colorScheme.outline else extendedColors.outlineVariant,
                        shape = CircleShape,
                    ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Strictly non-interactive numeric counter badge (REQ-2.5-S3)
                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = 32.dp, minHeight = 32.dp)
                            .background(
                                color = if (isEnabled) extendedColors.trashContainer else extendedColors.surfaceContainerHigh,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = trashCount.toString(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (isEnabled) extendedColors.trash else colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = "Items in Trash",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface,
                    )
                }

                Button(
                    onClick = onOpenTrash,
                    enabled = isEnabled,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                        disabledContainerColor = extendedColors.surfaceContainerHigh,
                        disabledContentColor = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    ),
                ) {
                    Text(
                        text = "Open Trash",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TrashCounterBarPreview() {
    CleanUpTheme {
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            TrashCounterBar(trashCount = 0, onOpenTrash = {})
            TrashCounterBar(trashCount = 6, onOpenTrash = {})
        }
    }
}
