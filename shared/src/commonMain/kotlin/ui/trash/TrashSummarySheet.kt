package ui.trash

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import model.Photo
import presentation.TrashSummaryUiState
import ui.classification.FullscreenPhotoModal
import ui.theme.CleanUpSpacing
import ui.theme.LocalCleanUpColors
import ui.theme.TabularMonoSmall
import ui.util.formatBytes
import ui.util.formatPhotoCount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashSummarySheet(
    month: Int,
    year: Int,
    uiState: TrashSummaryUiState,
    onDismiss: () -> Unit,
    onRecoverPhoto: (String) -> Unit,
    onRecoverAll: () -> Unit,
    onConfirmTrash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var previewPhoto by remember { mutableStateOf<Photo?>(null) }

    ModalBottomSheet(
        onDismissRequest = {
            if (!uiState.isDeleting) onDismiss()
        },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = extendedColors.surfaceContainer,
        contentColor = colorScheme.onSurface,
        scrimColor = extendedColors.surfaceLowest.copy(alpha = 0.72f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = CleanUpSpacing.pageMargin)
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = "Selected for Trash",
                style = MaterialTheme.typography.headlineLarge,
                color = colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${formatPhotoCount(uiState.trashedPhotos.size)} • ${formatBytes(uiState.totalBytes)} • Ready to send to Trash Bin",
                style = TabularMonoSmall,
                color = colorScheme.onSurfaceVariant,
            )

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.trash,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = extendedColors.outlineVariant)

            Spacer(modifier = Modifier.height(8.dp))

            PhotoThumbnailGrid(
                photos = uiState.trashedPhotos,
                enabled = !uiState.isDeleting,
                onRecoverPhoto = onRecoverPhoto,
                onPhotoClick = { photo -> previewPhoto = photo },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 380.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            TrashActionButtons(
                totalBytes = uiState.totalBytes,
                canConfirmTrash = uiState.canConfirmTrash,
                canRecoverAll = uiState.canRecoverAll,
                isDeleting = uiState.isDeleting,
                onConfirmTrashClick = onConfirmTrash,
                onRecoverAllClick = onRecoverAll,
            )
        }
    }

    val selectedPhoto = previewPhoto
    if (selectedPhoto != null) {
        Dialog(
            onDismissRequest = { previewPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            FullscreenPhotoModal(
                photo = selectedPhoto,
                month = month,
                year = year,
                onDismiss = { previewPhoto = null },
            )
        }
    }
}
