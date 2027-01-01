package ui.trash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import model.Photo
import presentation.GlobalTrashUiState
import presentation.TrashMonthSection
import ui.classification.FullscreenPhotoModal
import ui.theme.CleanUpSpacing
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors
import ui.theme.TabularMonoSmall
import ui.util.formatBytes
import ui.util.formatMonthYear
import ui.util.formatPhotoCount

@Composable
fun GlobalTrashScreen(
    uiState: GlobalTrashUiState,
    onBackClick: () -> Unit,
    onRecoverPhoto: (photoId: String, month: Int, year: Int) -> Unit,
    onRecoverAll: () -> Unit,
    onConfirmPermanentDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalCleanUpColors.current
    var previewTarget by remember { mutableStateOf<Triple<Photo, Int, Int>?>(null) }
    var showConfirmDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBackClick,
                    enabled = !uiState.isDeleting,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colorScheme.onSurface,
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column {
                    Text(
                        text = "Trash Bin",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorScheme.onSurface,
                    )
                    if (uiState.totalCount > 0) {
                        Text(
                            text = "${formatPhotoCount(uiState.totalCount)} • ${formatBytes(uiState.totalBytes)}",
                            style = TabularMonoSmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.trash,
                    modifier = Modifier.padding(horizontal = CleanUpSpacing.pageMargin, vertical = 4.dp),
                )
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = colorScheme.primary)
                    }
                }

                uiState.sections.isEmpty() -> {
                    EmptyGlobalTrashView(
                        onBackToGallery = onBackClick,
                        modifier = Modifier
                            .weight(1f)
                            .navigationBarsPadding(),
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            horizontal = CleanUpSpacing.pageMargin,
                            vertical = 12.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.sections.forEach { section ->
                            item(
                                key = "header-${section.year}-${section.month}",
                                span = { GridItemSpan(maxLineSpan) },
                            ) {
                                Text(
                                    text = "${formatMonthYear(section.month, section.year)} • ${formatPhotoCount(section.photos.size)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                                )
                            }

                            items(
                                items = section.photos,
                                key = { it.id },
                            ) { photo ->
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(extendedColors.surfaceContainerHigh)
                                        .clickable(enabled = !uiState.isDeleting) {
                                            previewTarget = Triple(photo, section.month, section.year)
                                        },
                                ) {
                                    AsyncImage(
                                        model = photo.uri,
                                        contentDescription = "Trashed photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )

                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(28.dp)
                                            .clickable(enabled = !uiState.isDeleting) {
                                                onRecoverPhoto(photo.id, section.month, section.year)
                                            },
                                        shape = CircleShape,
                                        color = extendedColors.surfaceLowest.copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.35f)),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                                contentDescription = "Recover photo",
                                                tint = colorScheme.onSurface,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = extendedColors.outlineVariant)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(extendedColors.surfaceContainer)
                            .navigationBarsPadding()
                            .padding(horizontal = CleanUpSpacing.pageMargin, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Button(
                            onClick = { showConfirmDeleteDialog = true },
                            enabled = uiState.canConfirmDelete && !uiState.isDeleting,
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
                            if (uiState.isDeleting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = extendedColors.onTrash,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Deleting...",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            } else {
                                Text(
                                    text = "Delete Permanently • ${formatBytes(uiState.totalBytes)}",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }

                        TextButton(
                            onClick = onRecoverAll,
                            enabled = uiState.canRecoverAll && !uiState.isDeleting,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Recover All",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (uiState.canRecoverAll && !uiState.isDeleting) {
                                    colorScheme.primary
                                } else {
                                    colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                },
                            )
                        }
                    }
                }
            }
        }

        val target = previewTarget
        if (target != null) {
            FullscreenPhotoModal(
                photo = target.first,
                month = target.second,
                year = target.third,
                onDismiss = { previewTarget = null },
            )
        }
    }

    if (showConfirmDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDeleteDialog = false },
            containerColor = extendedColors.surfaceContainer,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = "Delete ${formatPhotoCount(uiState.totalCount)} permanently?",
                    style = MaterialTheme.typography.headlineMedium,
                )
            },
            text = {
                Text(
                    text = "This will permanently remove ${formatPhotoCount(uiState.totalCount)} (${formatBytes(uiState.totalBytes)}) from your device storage. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDeleteDialog = false
                        onConfirmPermanentDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.trash,
                        contentColor = extendedColors.onTrash,
                    ),
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun EmptyGlobalTrashView(
    onBackToGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalCleanUpColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = CleanUpSpacing.pageMargin),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = extendedColors.surfaceContainer,
            border = BorderStroke(1.dp, extendedColors.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    modifier = Modifier.size(68.dp),
                    shape = CircleShape,
                    color = colorScheme.primaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Trash is empty",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Photos you swipe left will wait here until you review and delete them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onBackToGallery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        text = "Back to Gallery",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun GlobalTrashScreenPopulatedPreview() {
    CleanUpTheme {
        GlobalTrashScreen(
            uiState = GlobalTrashUiState(
                isLoading = false,
                sections = listOf(
                    TrashMonthSection(12, 2026, List(3) { Photo("d$it", "", 0L, 1_500_000L) }),
                    TrashMonthSection(11, 2026, List(3) { Photo("n$it", "", 0L, 1_500_000L) }),
                ),
                totalCount = 6,
                totalBytes = 9_000_000L,
                canConfirmDelete = true,
                canRecoverAll = true,
            ),
            onBackClick = {},
            onRecoverPhoto = { _, _, _ -> },
            onRecoverAll = {},
            onConfirmPermanentDelete = {},
        )
    }
}

@Preview
@Composable
private fun GlobalTrashScreenEmptyPreview() {
    CleanUpTheme {
        GlobalTrashScreen(
            uiState = GlobalTrashUiState(isLoading = false),
            onBackClick = {},
            onRecoverPhoto = { _, _, _ -> },
            onRecoverAll = {},
            onConfirmPermanentDelete = {},
        )
    }
}
