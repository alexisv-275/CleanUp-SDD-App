package ui.classification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import model.Photo
import presentation.ClassificationUiState
import ui.theme.CleanUpSpacing
import ui.theme.CleanUpTheme
import ui.theme.TabularMonoSmall
import ui.util.formatMonthYear

@Composable
fun ClassificationScreen(
    uiState: ClassificationUiState,
    onBackClick: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onUndoClick: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onCloseFullscreen: () -> Unit,
    onOpenTrash: () -> Unit,
    onRestartMonth: () -> Unit,
    onAnimationStarted: () -> Unit,
    onAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    var pendingSwipe by remember(uiState.activePhoto?.id) { mutableStateOf<SwipeDirection?>(null) }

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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colorScheme.onSurface,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatMonthYear(uiState.month, uiState.year),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                    if (!uiState.isFinished && uiState.totalCount > 0) {
                        Text(
                            text = "${uiState.currentIndex} / ${uiState.totalCount}",
                            style = TabularMonoSmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    } else if (uiState.isFinished) {
                        Text(
                            text = "Review Complete",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.primary,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(48.dp))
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

                uiState.isFinished || uiState.activePhoto == null -> {
                    ReviewCompleteView(
                        keptCount = uiState.keptCount,
                        trashCount = uiState.trashCount,
                        trashBytes = uiState.trashBytes,
                        onReviewTrashClick = onOpenTrash,
                        onReviewAgainClick = onRestartMonth,
                        onBackToGalleryClick = onBackClick,
                        modifier = Modifier.weight(1f),
                    )
                }

                else -> {
                    SwipeableCardStack(
                        activePhoto = uiState.activePhoto,
                        nextPhoto = uiState.nextPhoto,
                        programmaticSwipe = pendingSwipe,
                        onSwipeLeft = {
                            pendingSwipe = null
                            onSwipeLeft()
                        },
                        onSwipeRight = {
                            pendingSwipe = null
                            onSwipeRight()
                        },
                        onCardTap = onOpenFullscreen,
                        onAnimationStarted = onAnimationStarted,
                        onAnimationFinished = onAnimationFinished,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = CleanUpSpacing.pageMargin, vertical = 8.dp),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ActionControls(
                        canUndo = uiState.canUndo,
                        isAnimating = uiState.isAnimating,
                        onUndoClick = onUndoClick,
                        onDeleteClick = {
                            if (!uiState.isAnimating && pendingSwipe == null) {
                                pendingSwipe = SwipeDirection.LEFT
                            }
                        },
                        onKeepClick = {
                            if (!uiState.isAnimating && pendingSwipe == null) {
                                pendingSwipe = SwipeDirection.RIGHT
                            }
                        },
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TrashCounterBar(
                        trashCount = uiState.trashCount,
                        onOpenTrash = onOpenTrash,
                    )
                }
            }
        }

        if (uiState.isFullscreenOpen && uiState.activePhoto != null) {
            FullscreenPhotoModal(
                photo = uiState.activePhoto,
                month = uiState.month,
                year = uiState.year,
                onDismiss = onCloseFullscreen,
            )
        }
    }
}

@Preview
@Composable
private fun ClassificationScreenPreview() {
    CleanUpTheme {
        ClassificationScreen(
            uiState = ClassificationUiState(
                month = 12,
                year = 2026,
                isLoading = false,
                currentIndex = 10,
                totalCount = 250,
                activePhoto = Photo("10", "", 0L, 2_400_000L),
                nextPhoto = Photo("11", "", 0L, 1_900_000L),
                canUndo = true,
                trashCount = 6,
                trashBytes = 4_718_592L,
                keptCount = 3,
            ),
            onBackClick = {},
            onSwipeLeft = {},
            onSwipeRight = {},
            onUndoClick = {},
            onOpenFullscreen = {},
            onCloseFullscreen = {},
            onOpenTrash = {},
            onRestartMonth = {},
            onAnimationStarted = {},
            onAnimationFinished = {},
        )
    }
}
