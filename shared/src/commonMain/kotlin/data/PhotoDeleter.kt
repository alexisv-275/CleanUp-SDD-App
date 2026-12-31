package data

import model.DeleteResult

interface PhotoDeleter {
    suspend fun requestBatchDelete(photoIds: List<String>): DeleteResult
}
