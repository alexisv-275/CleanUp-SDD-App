package navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import di.AppContainer
import kotlinx.coroutines.launch
import ui.classification.ClassificationScreen
import ui.gallery.GalleryScreen
import ui.theme.LocalCleanUpColors
import ui.trash.GlobalTrashScreen
import ui.trash.TrashSummarySheet
import ui.util.formatBytes

private const val ROUTE_GALLERY = "gallery"
private const val ROUTE_GLOBAL_TRASH = "global_trash"
private const val ROUTE_CLASSIFICATION = "classification/{month}/{year}"

private fun classificationRoute(month: Int, year: Int): String = "classification/$month/$year"

@Composable
fun AppNavGraph(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val galleryViewModel = remember(appContainer) { appContainer.createGalleryViewModel() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val extendedColors = LocalCleanUpColors.current
    val colorScheme = MaterialTheme.colorScheme

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_GALLERY,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(ROUTE_GALLERY) {
                val galleryState by galleryViewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    galleryViewModel.refresh()
                }

                GalleryScreen(
                    uiState = galleryState,
                    onMonthClick = { month, year ->
                        navController.navigate(classificationRoute(month, year))
                    },
                    onConfirmResetMonth = { month, year ->
                        galleryViewModel.resetMonth(month, year)
                        navController.navigate(classificationRoute(month, year))
                    },
                    onRefresh = { galleryViewModel.refresh() },
                    onOpenGlobalTrash = {
                        navController.navigate(ROUTE_GLOBAL_TRASH)
                    },
                )
            }

            composable(ROUTE_GLOBAL_TRASH) {
                val globalTrashViewModel = remember(appContainer) {
                    appContainer.createGlobalTrashViewModel()
                }
                val globalTrashState by globalTrashViewModel.uiState.collectAsState()

                GlobalTrashScreen(
                    uiState = globalTrashState,
                    onBackClick = {
                        galleryViewModel.refresh()
                        navController.popBackStack()
                    },
                    onRecoverPhoto = { photoId, month, year ->
                        globalTrashViewModel.recoverPhoto(photoId, month, year)
                        galleryViewModel.refresh()
                    },
                    onRecoverAll = {
                        globalTrashViewModel.recoverAll()
                        galleryViewModel.refresh()
                    },
                    onConfirmPermanentDelete = {
                        globalTrashViewModel.confirmPermanentDelete { freedBytes ->
                            galleryViewModel.refresh()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Permanently deleted • ${formatBytes(freedBytes)} freed",
                                )
                            }
                        }
                    },
                )
            }

            composable(
                route = ROUTE_CLASSIFICATION,
                arguments = listOf(
                    navArgument("month") { type = NavType.IntType },
                    navArgument("year") { type = NavType.IntType },
                ),
            ) { backStackEntry ->
                val month = backStackEntry.arguments?.read { getIntOrNull("month") } ?: 1
                val year = backStackEntry.arguments?.read { getIntOrNull("year") } ?: 2026

                val classificationViewModel = remember(appContainer, month, year) {
                    appContainer.createClassificationViewModel(month, year)
                }
                val trashSummaryViewModel = remember(appContainer, month, year) {
                    appContainer.createTrashSummaryViewModel()
                }

                val classificationState by classificationViewModel.uiState.collectAsState()
                val trashState by trashSummaryViewModel.uiState.collectAsState()

                var isTrashSheetOpen by remember(month, year) { mutableStateOf(false) }
                var autoOpenedOnFinish by remember(month, year) { mutableStateOf(false) }

                LaunchedEffect(classificationState.trashedPhotos) {
                    trashSummaryViewModel.setTrashedPhotos(
                        month = month,
                        year = year,
                        photos = classificationState.trashedPhotos,
                    )
                }

                LaunchedEffect(classificationState.isFinished, classificationState.trashCount) {
                    if (classificationState.isFinished && classificationState.trashCount > 0 && !autoOpenedOnFinish) {
                        autoOpenedOnFinish = true
                        isTrashSheetOpen = true
                    } else if (!classificationState.isFinished) {
                        autoOpenedOnFinish = false
                    }
                }

                ClassificationScreen(
                    uiState = classificationState,
                    onBackClick = {
                        galleryViewModel.refresh()
                        navController.popBackStack()
                    },
                    onSwipeLeft = { classificationViewModel.onSwipeLeft() },
                    onSwipeRight = { classificationViewModel.onSwipeRight() },
                    onUndoClick = { classificationViewModel.onUndo() },
                    onOpenFullscreen = { classificationViewModel.onOpenFullscreen() },
                    onCloseFullscreen = { classificationViewModel.onCloseFullscreen() },
                    onOpenTrash = {
                        if (classificationState.trashCount > 0) {
                            isTrashSheetOpen = true
                        }
                    },
                    onRestartMonth = {
                        autoOpenedOnFinish = false
                        classificationViewModel.restartMonth()
                    },
                    onAnimationStarted = { classificationViewModel.onAnimationStarted() },
                    onAnimationFinished = { classificationViewModel.onAnimationFinished() },
                )

                if (isTrashSheetOpen) {
                    TrashSummarySheet(
                        month = month,
                        year = year,
                        uiState = trashState,
                        onDismiss = { isTrashSheetOpen = false },
                        onRecoverPhoto = { photoId ->
                            trashSummaryViewModel.recoverPhoto(photoId)
                            classificationViewModel.syncExternalTrashChange()
                            galleryViewModel.refresh()
                        },
                        onRecoverAll = {
                            trashSummaryViewModel.recoverAll()
                            classificationViewModel.syncExternalTrashChange()
                            galleryViewModel.refresh()
                            isTrashSheetOpen = false
                        },
                        onConfirmTrash = {
                            trashSummaryViewModel.confirmMoveToTrash { freedBytes ->
                                isTrashSheetOpen = false
                                classificationViewModel.syncExternalTrashChange()
                                galleryViewModel.refresh()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "Moved to Trash • ${formatBytes(freedBytes)} freed",
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = extendedColors.surfaceContainerHigh,
                contentColor = colorScheme.onSurface,
            )
        }
    }
}
