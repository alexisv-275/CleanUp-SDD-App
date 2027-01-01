package db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.aletsis.cleanup.db.CleanUpDatabase
import kotlinx.coroutines.test.runTest
import model.ClassificationDecision
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhotoStatusRepositoryImplTest {

    private fun withRepository(
        block: suspend (PhotoStatusRepositoryImpl) -> Unit,
    ) = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            CleanUpDatabase.Schema.create(driver)
            val database = CleanUpDatabase(driver)
            var tick = 0L
            val repository = PhotoStatusRepositoryImpl(
                queries = database.photo_statusQueries,
                clock = { ++tick },
            )
            block(repository)
        } finally {
            driver.close()
        }
    }

    @Test
    fun saveStatusInsertsImmediatelyAndUpsertsExistingPhoto() = withRepository { repo ->
        repo.saveStatus(photoId = "p1", month = 5, year = 2026, decision = ClassificationDecision.KEEP)
        assertEquals(
            mapOf("p1" to ClassificationDecision.KEEP),
            repo.getStatusesForMonth(month = 5, year = 2026),
        )

        repo.saveStatus(photoId = "p1", month = 5, year = 2026, decision = ClassificationDecision.DELETE)
        assertEquals(
            mapOf("p1" to ClassificationDecision.DELETE),
            repo.getStatusesForMonth(month = 5, year = 2026),
        )
    }

    @Test
    fun getStatusesForMonthAndGetAllStatusesReturnExpectedEntries() = withRepository { repo ->
        repo.saveStatus("may_1", 5, 2026, ClassificationDecision.KEEP)
        repo.saveStatus("may_2", 5, 2026, ClassificationDecision.DELETE)
        repo.saveStatus("apr_1", 4, 2026, ClassificationDecision.DELETE)

        assertEquals(
            mapOf(
                "may_1" to ClassificationDecision.KEEP,
                "may_2" to ClassificationDecision.DELETE,
            ),
            repo.getStatusesForMonth(5, 2026),
        )
        assertEquals(
            mapOf("apr_1" to ClassificationDecision.DELETE),
            repo.getStatusesForMonth(4, 2026),
        )
        assertEquals(
            mapOf(
                "may_1" to ClassificationDecision.KEEP,
                "may_2" to ClassificationDecision.DELETE,
                "apr_1" to ClassificationDecision.DELETE,
            ),
            repo.getAllStatuses(),
        )
    }

    @Test
    fun clearMonthDeletesOnlyTargetMonthAndYear() = withRepository { repo ->
        repo.saveStatus("may_1", 5, 2026, ClassificationDecision.KEEP)
        repo.saveStatus("apr_1", 4, 2026, ClassificationDecision.DELETE)
        repo.saveStatus("may_2025", 5, 2025, ClassificationDecision.KEEP)

        repo.clearMonth(month = 5, year = 2026)

        assertTrue(repo.getStatusesForMonth(5, 2026).isEmpty())
        assertEquals(
            mapOf(
                "apr_1" to ClassificationDecision.DELETE,
                "may_2025" to ClassificationDecision.KEEP,
            ),
            repo.getAllStatuses(),
        )
    }

    @Test
    fun clearStatusesDeletesSpecifiedIdsAndSafelyHandlesEmptyList() = withRepository { repo ->
        repo.saveStatus("p1", 5, 2026, ClassificationDecision.DELETE)
        repo.saveStatus("p2", 5, 2026, ClassificationDecision.DELETE)
        repo.saveStatus("p3", 5, 2026, ClassificationDecision.KEEP)

        // Empty list must not crash SQL IN () clause
        repo.clearStatuses(emptyList())
        assertEquals(3, repo.getAllStatuses().size)

        repo.clearStatuses(listOf("p1", "p2"))
        assertEquals(
            mapOf("p3" to ClassificationDecision.KEEP),
            repo.getAllStatuses(),
        )
    }
}
