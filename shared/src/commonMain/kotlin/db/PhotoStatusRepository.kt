package db

import model.ClassificationDecision

interface PhotoStatusRepository {
    suspend fun getStatusesForMonth(month: Int, year: Int): Map<String, ClassificationDecision>
    suspend fun getAllStatuses(): Map<String, ClassificationDecision>
    suspend fun saveStatus(
        photoId: String,
        month: Int,
        year: Int,
        decision: ClassificationDecision,
    )
    suspend fun clearStatuses(photoIds: List<String>)
    suspend fun clearMonth(month: Int, year: Int)
}
