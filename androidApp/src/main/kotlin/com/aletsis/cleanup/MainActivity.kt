package com.aletsis.cleanup

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import data.PhotoDeleterAndroid
import di.createAndroidAppContainer
import ui.DeleteRequestLauncher

class MainActivity : ComponentActivity() {

    private var hasGalleryPermission by mutableStateOf(false)
    private lateinit var photoDeleter: PhotoDeleterAndroid
    private lateinit var deleteRequestLauncher: DeleteRequestLauncher

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasGalleryPermission = granted || checkGalleryPermission()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        photoDeleter = PhotoDeleterAndroid(applicationContext)
        deleteRequestLauncher = DeleteRequestLauncher(this)
        deleteRequestLauncher.attachTo(photoDeleter)

        val appContainer = createAndroidAppContainer(
            context = applicationContext,
            photoDeleter = photoDeleter,
        )

        hasGalleryPermission = checkGalleryPermission()
        if (!hasGalleryPermission) {
            permissionLauncher.launch(requiredGalleryPermission())
        }

        setContent {
            App(
                appContainer = appContainer,
                hasGalleryPermission = hasGalleryPermission,
                onOpenSettings = { openAppSettings() },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        hasGalleryPermission = checkGalleryPermission()
    }

    override fun onDestroy() {
        if (::deleteRequestLauncher.isInitialized && ::photoDeleter.isInitialized) {
            deleteRequestLauncher.detachFrom(photoDeleter)
        }
        super.onDestroy()
    }

    private fun requiredGalleryPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private fun checkGalleryPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            requiredGalleryPermission(),
        ) == PackageManager.PERMISSION_GRANTED

    private fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null),
        )
        startActivity(intent)
    }
}
