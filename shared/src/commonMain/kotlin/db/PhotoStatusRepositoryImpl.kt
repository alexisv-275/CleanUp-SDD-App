package db

import com.aletsis.cleanup.db.Photo_statusQueries
import model.ClassificationDecision

class PhotoStatusRepositoryImpl(
    private val queries: Photo_statusQueries,
    private val clock: () -> Long = { 0L },
) : PhotoStatusRepository {

    override suspend fun getStatusesForMonth(
        month: Int,
        year: Int,
    ): Map<String, ClassificationDecision> =
        queries
            .selectByMonthAndYear(month = month.toLong(), year = year.toLong())
            .executeAsList()
            .mapNotNull { row ->
                row.status.toDecisionOrNull()?.let { decision -> row.photo_id to decision }
            }
            .toMap()

    override suspend fun getAllStatuses(): Map<String, ClassificationDecision> =
        queries
            .selectAll()
            .executeAsList()
            .mapNotNull { row ->
                row.status.toDecisionOrNull()?.let { decision -> row.photo_id to decision }
            }
            .toMap()

    override suspend fun saveStatus(
        photoId: String,
        month: Int,
        year: Int,
        decision: ClassificationDecision,
    ) {
        queries.upsertStatus(
            photo_id = photoId,
            month = month.toLong(),
            year = year.toLong(),
            status = decision.toDbStatus(),
            updated_at = clock(),
        )
    }

    override suspend fun clearStatuses(photoIds: List<String>) {
        if (photoIds.isEmpty()) return
        queries.deleteByIds(photoIds)
    }

    override suspend fun clearMonth(month: Int, year: Int) {
        queries.deleteByMonthAndYear(month = month.toLong(), year = year.toLong())
    }

    private fun ClassificationDecision.toDbStatus(): String = when (this) {
        ClassificationDecision.KEEP -> STATUS_KEPT
        ClassificationDecision.DELETE -> STATUS_PENDING_DELETE
        ClassificationDecision.IN_TRASH -> STATUS_IN_TRASH
    }

    private fun String.toDecisionOrNull(): ClassificationDecision? = when (this) {
        STATUS_KEPT, "KEEP" -> ClassificationDecision.KEEP
        STATUS_PENDING_DELETE, STATUS_TRASHED_LEGACY, "DELETE" -> ClassificationDecision.DELETE
        STATUS_IN_TRASH -> ClassificationDecision.IN_TRASH
        else -> null
    }

    private companion object {
        const val STATUS_KEPT = "KEPT"
        const val STATUS_PENDING_DELETE = "PENDING_DELETE"
        const val STATUS_TRASHED_LEGACY = "TRASHED"
        const val STATUS_IN_TRASH = "IN_TRASH"
    }
}
