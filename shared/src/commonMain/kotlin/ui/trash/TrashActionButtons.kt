package ui.trash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors
import ui.util.formatBytes

@Composable
fun TrashActionButtons(
    totalBytes: Long,
    canConfirmTrash: Boolean,
    canRecoverAll: Boolean,
    isDeleting: Boolean,
    onConfirmTrashClick: () -> Unit,
    onRecoverAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Button(
            onClick = onConfirmTrashClick,
            enabled = canConfirmTrash && !isDeleting,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = extendedColors.trash,
                contentColor = extendedColors.onTrash,
                disabledContainerColor = extendedColors.surfaceContainerHigh,
                disabledContentColor = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            ),
        ) {
            if (isDeleting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = extendedColors.onTrash,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Sending to Trash Bin...",
                    style = MaterialTheme.typography.labelLarge,
                )
            } else {
                Text(
                    text = "Send to Trash Bin • ${formatBytes(totalBytes)}",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        TextButton(
            onClick = onRecoverAllClick,
            enabled = canRecoverAll && !isDeleting,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Recover All",
                style = MaterialTheme.typography.labelLarge,
                color = if (canRecoverAll && !isDeleting) {
                    colorScheme.primary
                } else {
                    colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                },
            )
        }
    }
}

@Preview
@Composable
private fun TrashActionButtonsPreview() {
    CleanUpTheme {
        TrashActionButtons(
            totalBytes = 4_718_592L,
            canConfirmTrash = true,
            canRecoverAll = true,
            isDeleting = false,
            onConfirmTrashClick = {},
            onRecoverAllClick = {},
            modifier = Modifier
                .background(LocalCleanUpColors.current.surfaceContainer)
                .padding(16.dp),
        )
    }
}
