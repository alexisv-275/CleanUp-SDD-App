package ui.gallery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import presentation.GalleryUiState
import presentation.MonthSummaryUi
import ui.theme.CleanUpSpacing
import ui.theme.CleanUpTheme
import ui.theme.LocalCleanUpColors
import ui.theme.TabularMonoSmall
import ui.util.formatBytes
import ui.util.formatMonthYear

@Composable
fun GalleryScreen(
    uiState: GalleryUiState,
    onMonthClick: (month: Int, year: Int) -> Unit,
    onConfirmResetMonth: (month: Int, year: Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenGlobalTrash: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = LocalCleanUpColors.current
    var monthPendingReset by remember { mutableStateOf<MonthSummaryUi?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = CleanUpSpacing.pageMargin,
                    end = 12.dp,
                    top = 16.dp,
                    bottom = 8.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "CleanUp",
                style = MaterialTheme.typography.displayLarge,
                color = colorScheme.onBackground,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh gallery",
                        tint = colorScheme.onSurfaceVariant,
                    )
                }

                IconButton(onClick = onOpenGlobalTrash) {
                    BadgedBox(
                        badge = {
                            if (uiState.totalTrashedCount > 0) {
                                Badge(
                                    containerColor = extendedColors.trash,
                                    contentColor = extendedColors.onTrash,
                                ) {
                                    Text(
                                        text = if (uiState.totalTrashedCount > 99) {
                                            "99+"
                                        } else {
                                            uiState.totalTrashedCount.toString()
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Open Trash Bin",
                            tint = if (uiState.totalTrashedCount > 0) {
                                colorScheme.onSurface
                            } else {
                                colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }

        if (uiState.totalPhotosCount > 0) {
            GallerySummaryStrip(
                reviewedCount = uiState.totalReviewedCount,
                totalPhotosCount = uiState.totalPhotosCount,
                trashedCount = uiState.totalTrashedCount,
                trashedBytes = uiState.totalTrashedBytes,
                modifier = Modifier.padding(
                    horizontal = CleanUpSpacing.pageMargin,
                    vertical = 8.dp,
                ),
            )
        }

        when {
            uiState.isLoading && uiState.months.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            }

            uiState.errorMessage != null && uiState.months.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CleanUpSpacing.pageMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = extendedColors.trash,
                        )
                        Button(onClick = onRefresh) {
                            Text("Try again")
                        }
                    }
                }
            }

            uiState.months.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CleanUpSpacing.pageMargin),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = "No photos found",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colorScheme.onBackground,
                        )
                        Text(
                            text = "Your gallery is currently empty.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = CleanUpSpacing.pageMargin,
                        vertical = 12.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = uiState.months,
                        key = { "${it.year}-${it.month}" },
                    ) { month ->
                        MonthCard(
                            month = month,
                            onClick = {
                                if (month.isCompleted) {
                                    monthPendingReset = month
                                } else {
                                    onMonthClick(month.month, month.year)
                                }
                            },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    val pending = monthPendingReset
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { monthPendingReset = null },
            containerColor = extendedColors.surfaceContainer,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurfaceVariant,
            title = {
                Text(
                    text = "Review ${formatMonthYear(pending.month, pending.year)} again?",
                    style = MaterialTheme.typography.headlineMedium,
                )
            },
            text = {
                Text(
                    text = "This will reset your review progress for the remaining photos in this month so you can classify them again.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        monthPendingReset = null
                        onConfirmResetMonth(pending.month, pending.year)
                    },
                ) {
                    Text("Review again")
                }
            },
            dismissButton = {
                TextButton(onClick = { monthPendingReset = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun GallerySummaryStrip(
    reviewedCount: Int,
    totalPhotosCount: Int,
    trashedCount: Int,
    trashedBytes: Long,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = extendedColors.surfaceContainerHigh,
        border = BorderStroke(1.dp, extendedColors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Reviewed",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$reviewedCount / $totalPhotosCount photos",
                    style = TabularMonoSmall,
                    color = colorScheme.onSurface,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Ready to free",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (trashedCount > 0) formatBytes(trashedBytes) else "0 MB",
                    style = TabularMonoSmall,
                    color = if (trashedCount > 0) extendedColors.trash else colorScheme.primary,
                )
            }
        }
    }
}

@Preview
@Composable
private fun GalleryScreenPreview() {
    CleanUpTheme {
        GalleryScreen(
            uiState = GalleryUiState(
                isLoading = false,
                totalPhotosCount = 815,
                totalReviewedCount = 342,
                totalTrashedCount = 6,
                totalTrashedBytes = 4_718_592L,
                months = listOf(
                    MonthSummaryUi(12, 2026, null, 249, 6, 6, 385_351_680L, 4_718_592L, 2, false),
                    MonthSummaryUi(11, 2026, null, 186, 152, 0, 181_508_505L, 0L, 81, false),
                    MonthSummaryUi(10, 2026, null, 115, 115, 0, 141_348_044L, 0L, 100, true),
                    MonthSummaryUi(8, 2026, null, 204, 0, 0, 331_874_304L, 0L, 0, false),
                ),
            ),
            onMonthClick = { _, _ -> },
            onConfirmResetMonth = { _, _ -> },
            onRefresh = {},
        )
    }
}
