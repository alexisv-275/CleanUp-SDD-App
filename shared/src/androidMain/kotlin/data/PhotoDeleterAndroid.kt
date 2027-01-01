package data

import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import model.DeleteResult

class PhotoDeleterAndroid(
    private val context: Context,
    var onLaunchIntentSender: (suspend (IntentSender) -> Boolean)? = null
) : PhotoDeleter {

    override suspend fun requestBatchDelete(photoIds: List<String>): DeleteResult {
        if (photoIds.isEmpty()) return DeleteResult.Success

        val validEntries = mutableListOf<Pair<String, Uri>>()
        val invalidIds = mutableListOf<String>()

        for (id in photoIds) {
            val numericId = id.toLongOrNull()
            if (numericId != null) {
                val uri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    numericId
                )
                validEntries.add(id to uri)
            } else {
                invalidIds.add(id)
            }
        }

        if (validEntries.isEmpty()) {
            return DeleteResult.PartialSuccess(failedIds = invalidIds)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            deleteWithMediaStoreApi30(validEntries, invalidIds, permanent = false)
        } else {
            deleteLegacyApi24To29(validEntries, invalidIds)
        }
    }

    override suspend fun requestPermanentDelete(photoIds: List<String>): DeleteResult {
        if (photoIds.isEmpty()) return DeleteResult.Success

        val validEntries = mutableListOf<Pair<String, Uri>>()
        val invalidIds = mutableListOf<String>()

        for (id in photoIds) {
            val numericId = id.toLongOrNull()
            if (numericId != null) {
                val uri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    numericId,
                )
                validEntries.add(id to uri)
            } else {
                invalidIds.add(id)
            }
        }

        if (validEntries.isEmpty()) {
            return DeleteResult.PartialSuccess(failedIds = invalidIds)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            deleteWithMediaStoreApi30(validEntries, invalidIds, permanent = true)
        } else {
            deleteLegacyApi24To29(validEntries, invalidIds)
        }
    }

    private suspend fun deleteWithMediaStoreApi30(
        validEntries: List<Pair<String, Uri>>,
        invalidIds: List<String>,
        permanent: Boolean,
    ): DeleteResult {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return DeleteResult.Cancelled
        }

        val launcher = onLaunchIntentSender ?: return DeleteResult.Cancelled
        val uris = validEntries.map { it.second }
        val pendingIntent = if (permanent) {
            MediaStore.createDeleteRequest(context.contentResolver, uris)
        } else {
            MediaStore.createTrashRequest(context.contentResolver, uris, true)
        }

        val confirmed = launcher(pendingIntent.intentSender)
        if (!confirmed) {
            return DeleteResult.Cancelled
        }

        val validIds = validEntries.map { it.first }
        val stillActiveIds = queryStillActiveIds(validIds, excludeTrashed = !permanent)
        val failedIds = buildList {
            addAll(stillActiveIds)
            addAll(invalidIds)
        }.distinct()

        return if (failedIds.isEmpty()) {
            DeleteResult.Success
        } else {
            DeleteResult.PartialSuccess(failedIds = failedIds)
        }
    }

    private suspend fun deleteLegacyApi24To29(
        validEntries: List<Pair<String, Uri>>,
        invalidIds: List<String>
    ): DeleteResult {
        var anyDeleted = false

        for ((_, uri) in validEntries) {
            when (val outcome = tryDeleteSingle(uri)) {
                SingleDeleteOutcome.Deleted -> anyDeleted = true
                SingleDeleteOutcome.Failed -> Unit
                is SingleDeleteOutcome.RequiresConsent -> {
                    val launcher = onLaunchIntentSender
                    if (launcher == null) {
                        if (!anyDeleted) return DeleteResult.Cancelled
                        break
                    }

                    val confirmed = launcher(outcome.intentSender)
                    if (!confirmed) {
                        if (!anyDeleted) return DeleteResult.Cancelled
                        break
                    }

                    val retryOutcome = tryDeleteSingle(uri)
                    if (retryOutcome is SingleDeleteOutcome.Deleted) {
                        anyDeleted = true
                    }
                }
            }
        }

        val validIds = validEntries.map { it.first }
        val stillActiveIds = queryStillActiveIds(validIds, excludeTrashed = false)
        val failedIds = buildList {
            addAll(stillActiveIds)
            addAll(invalidIds)
        }.distinct()

        return if (failedIds.isEmpty()) {
            DeleteResult.Success
        } else {
            DeleteResult.PartialSuccess(failedIds = failedIds)
        }
    }

    private suspend fun tryDeleteSingle(uri: Uri): SingleDeleteOutcome =
        withContext(Dispatchers.IO) {
            try {
                val rows = context.contentResolver.delete(uri, null, null)
                if (rows > 0) SingleDeleteOutcome.Deleted else SingleDeleteOutcome.Failed
            } catch (e: SecurityException) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    e is RecoverableSecurityException
                ) {
                    SingleDeleteOutcome.RequiresConsent(e.userAction.actionIntent.intentSender)
                } else {
                    SingleDeleteOutcome.Failed
                }
            }
        }

    private suspend fun queryStillActiveIds(
        photoIds: List<String>,
        excludeTrashed: Boolean
    ): List<String> = withContext(Dispatchers.IO) {
        if (photoIds.isEmpty()) return@withContext emptyList()

        val activeIds = mutableSetOf<String>()
        val projection = arrayOf(MediaStore.Images.Media._ID)

        for (chunk in photoIds.chunked(QUERY_CHUNK_SIZE)) {
            val placeholders = chunk.joinToString(separator = ",") { "?" }
            val selection = if (excludeTrashed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                "${MediaStore.Images.Media._ID} IN ($placeholders) AND ${MediaStore.MediaColumns.IS_TRASHED} = 0"
            } else {
                "${MediaStore.Images.Media._ID} IN ($placeholders)"
            }

            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                chunk.toTypedArray(),
                null
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                while (cursor.moveToNext()) {
                    activeIds.add(cursor.getLong(idColumn).toString())
                }
            }
        }

        photoIds.filter { it in activeIds }
    }

    private sealed class SingleDeleteOutcome {
        data object Deleted : SingleDeleteOutcome()
        data object Failed : SingleDeleteOutcome()
        data class RequiresConsent(val intentSender: IntentSender) : SingleDeleteOutcome()
    }

    private companion object {
        const val QUERY_CHUNK_SIZE = 500
    }
}
