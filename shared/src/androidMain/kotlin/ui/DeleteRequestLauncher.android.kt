package ui

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import data.PhotoDeleterAndroid
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class DeleteRequestLauncher(
    activity: ComponentActivity,
) {
    private val launchMutex = Mutex()
    private var pendingResult: CompletableDeferred<Boolean>? = null

    private val launcher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val confirmed = result.resultCode == Activity.RESULT_OK
        pendingResult?.complete(confirmed)
        pendingResult = null
    }

    fun attachTo(photoDeleter: PhotoDeleterAndroid) {
        photoDeleter.onLaunchIntentSender = { intentSender ->
            launchMutex.withLock {
                val deferred = CompletableDeferred<Boolean>()
                pendingResult = deferred
                withContext(Dispatchers.Main.immediate) {
                    launcher.launch(IntentSenderRequest.Builder(intentSender).build())
                }
                deferred.await()
            }
        }
    }

    fun detachFrom(photoDeleter: PhotoDeleterAndroid) {
        photoDeleter.onLaunchIntentSender = null
        pendingResult?.cancel()
        pendingResult = null
    }
}
