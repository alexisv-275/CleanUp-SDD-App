package com.aletsis.cleanup

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ComposeUIViewController
import di.createIosAppContainer
import platform.Foundation.NSURL
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusLimited
import platform.Photos.PHAuthorizationStatusNotDetermined
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

fun MainViewController() = ComposeUIViewController {
    val appContainer = remember { createIosAppContainer() }
    var hasPermission by remember {
        mutableStateOf(isPhotoPermissionGranted(PHPhotoLibrary.authorizationStatus()))
    }

    LaunchedEffect(Unit) {
        val currentStatus = PHPhotoLibrary.authorizationStatus()
        if (currentStatus == PHAuthorizationStatusNotDetermined) {
            PHPhotoLibrary.requestAuthorization { newStatus ->
                hasPermission = isPhotoPermissionGranted(newStatus)
            }
        } else {
            hasPermission = isPhotoPermissionGranted(currentStatus)
        }
    }

    App(
        appContainer = appContainer,
        hasGalleryPermission = hasPermission,
        onOpenSettings = {
            val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
            if (url != null) {
                UIApplication.sharedApplication.openURL(url)
            }
        },
    )
}

private fun isPhotoPermissionGranted(status: Long): Boolean =
    status == PHAuthorizationStatusAuthorized || status == PHAuthorizationStatusLimited
