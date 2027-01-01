package com.aletsis.cleanup

import androidx.compose.runtime.Composable
import di.AppContainer
import navigation.AppNavGraph
import ui.gallery.PermissionRequiredView
import ui.theme.CleanUpTheme

@Composable
fun App(
    appContainer: AppContainer,
    hasGalleryPermission: Boolean,
    onOpenSettings: () -> Unit,
) {
    CleanUpTheme {
        if (hasGalleryPermission) {
            AppNavGraph(appContainer = appContainer)
        } else {
            PermissionRequiredView(onOpenSettingsClick = onOpenSettings)
        }
    }
}
