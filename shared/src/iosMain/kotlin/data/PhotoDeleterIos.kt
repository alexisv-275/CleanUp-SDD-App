package data

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import model.DeleteResult
import platform.Photos.PHAsset
import platform.Photos.PHAssetChangeRequest
import platform.Photos.PHPhotoLibrary
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
class PhotoDeleterIos : PhotoDeleter {

    override suspend fun requestBatchDelete(photoIds: List<String>): DeleteResult {
        if (photoIds.isEmpty()) {
            return DeleteResult.Success
        }

        val assets = PHAsset.fetchAssetsWithLocalIdentifiers(photoIds, null)
        if (assets.count.toInt() == 0) {
            return DeleteResult.Success
        }

        return suspendCancellableCoroutine { continuation ->
            PHPhotoLibrary.sharedPhotoLibrary().performChanges(
                changeBlock = {
                    PHAssetChangeRequest.deleteAssets(assets)
                },
                completionHandler = { success, error ->
                    if (!continuation.isActive) return@performChanges

                    val result = when {
                        success -> DeleteResult.Success
                        error?.code == PH_PHOTOS_ERROR_USER_CANCELLED -> DeleteResult.Cancelled
                        else -> {
                            val remainingIds = findRemainingAssetIds(photoIds)
                            DeleteResult.PartialSuccess(remainingIds.ifEmpty { photoIds })
                        }
                    }
                    continuation.resume(result)
                }
            )
        }
    }

    override suspend fun requestPermanentDelete(photoIds: List<String>): DeleteResult =
        requestBatchDelete(photoIds)

    private fun findRemainingAssetIds(photoIds: List<String>): List<String> {
        val remaining = PHAsset.fetchAssetsWithLocalIdentifiers(photoIds, null)
        val count = remaining.count.toInt()
        if (count == 0) return emptyList()

        val result = ArrayList<String>(count)
        for (index in 0 until count) {
            val asset = remaining.objectAtIndex(index.toULong()) as? PHAsset
            if (asset != null) {
                result.add(asset.localIdentifier)
            }
        }
        return result
    }

    private companion object {
        // PHPhotosErrorUserCancelled raw value from Apple Photos framework (PHPhotosErrorDomain)
        const val PH_PHOTOS_ERROR_USER_CANCELLED = 3072L
    }
}
