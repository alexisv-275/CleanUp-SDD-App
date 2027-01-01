package presentation

import data.GalleryRepository
import data.PhotoDeleter
import db.PhotoStatusRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import model.ClassificationDecision
import model.DeleteResult
import model.MonthGroup
import model.Photo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GlobalTrashViewModelTest {

    private class FakeGalleryRepository(
        var groups: List<MonthGroup>,
    ) : GalleryRepository {
        override suspend fun getMonthGroups(): List<MonthGroup> = groups
        override suspend fun getPhotosForMonth(month: Int, year: Int): List<Photo> =
            groups.firstOrNull { it.month == month && it.year == year }?.photos.orEmpty()
    }

    private class FakePhotoDeleter(
        var result: DeleteResult = DeleteResult.Success,
    ) : PhotoDeleter {
        val permanentDeletedBatches = mutableListOf<List<String>>()
        override suspend fun requestBatchDelete(photoIds: List<String>): DeleteResult = result
        override suspend fun requestPermanentDelete(photoIds: List<String>): DeleteResult {
            permanentDeletedBatches.add(photoIds)
            return result
        }
    }

    private class FakePhotoStatusRepository : PhotoStatusRepository {
        val statuses = mutableMapOf<String, ClassificationDecision>()
        override suspend fun getStatusesForMonth(month: Int, year: Int): Map<String, ClassificationDecision> =
            statuses.toMap()
        override suspend fun getAllStatuses(): Map<String, ClassificationDecision> = statuses.toMap()
        override suspend fun saveStatus(photoId: String, month: Int, year: Int, decision: ClassificationDecision) {
            statuses[photoId] = decision
        }
        override suspend fun clearStatuses(photoIds: List<String>) {
            photoIds.forEach { statuses.remove(it) }
        }
        override suspend fun clearMonth(month: Int, year: Int) {
            statuses.clear()
        }
    }

    private fun sampleGroups(): List<MonthGroup> = listOf(
        MonthGroup(
            month = 11,
            year = 2026,
            photos = listOf(
                Photo("n1", "uri://n1", 200L, 1_500L),
                Photo("n2", "uri://n2", 100L, 2_500L),
            ),
            reviewedCount = 0,
        ),
        MonthGroup(
            month = 12,
            year = 2026,
            photos = listOf(
                Photo("d1", "uri://d1", 400L, 3_000L),
                Photo("d2", "uri://d2", 300L, 4_000L),
            ),
            reviewedCount = 0,
        ),
    )

    @Test
    fun groupsOnlyConfirmedInTrashPhotosDescendingByMonthAndComputesTotals() = runTest {
        val statusRepo = FakePhotoStatusRepository().apply {
            statuses["d1"] = ClassificationDecision.IN_TRASH
            statuses["d2"] = ClassificationDecision.DELETE // staged in month, must NOT appear yet
            statuses["n1"] = ClassificationDecision.IN_TRASH
            statuses["n2"] = ClassificationDecision.IN_TRASH
        }
        val viewModel = GlobalTrashViewModel(
            galleryRepository = FakeGalleryRepository(sampleGroups()),
            photoDeleter = FakePhotoDeleter(),
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.sections.size)
        assertEquals(12, state.sections[0].month)
        assertEquals(listOf("d1"), state.sections[0].photos.map { it.id })
        assertEquals(11, state.sections[1].month)
        assertEquals(listOf("n1", "n2"), state.sections[1].photos.map { it.id })
        assertEquals(3, state.totalCount)
        assertEquals(7_000L, state.totalBytes)
        assertTrue(state.canConfirmDelete)
        assertTrue(state.canRecoverAll)
    }

    @Test
    fun recoverPhotoAndRecoverAllUpdateSectionsAndPersistence() = runTest {
        val statusRepo = FakePhotoStatusRepository().apply {
            statuses["d1"] = ClassificationDecision.IN_TRASH
            statuses["n1"] = ClassificationDecision.IN_TRASH
        }
        val viewModel = GlobalTrashViewModel(
            galleryRepository = FakeGalleryRepository(sampleGroups()),
            photoDeleter = FakePhotoDeleter(),
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        viewModel.recoverPhoto("d1", month = 12, year = 2026)
        advanceUntilIdle()

        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["d1"])
        assertEquals(1, viewModel.uiState.value.sections.size)
        assertEquals(1, viewModel.uiState.value.totalCount)

        viewModel.recoverAll()
        advanceUntilIdle()

        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["n1"])
        assertTrue(viewModel.uiState.value.sections.isEmpty())
        assertEquals(0, viewModel.uiState.value.totalCount)
        assertFalse(viewModel.uiState.value.canConfirmDelete)
        assertFalse(viewModel.uiState.value.canRecoverAll)
    }

    @Test
    fun confirmPermanentDeleteHandlesSuccessPartialAndCancelled() = runTest {
        val statusRepo = FakePhotoStatusRepository().apply {
            statuses["d1"] = ClassificationDecision.IN_TRASH
            statuses["n1"] = ClassificationDecision.IN_TRASH
        }
        val deleter = FakePhotoDeleter(result = DeleteResult.Cancelled)
        val viewModel = GlobalTrashViewModel(
            galleryRepository = FakeGalleryRepository(sampleGroups()),
            photoDeleter = deleter,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        // Cancelled keeps items intact
        viewModel.confirmPermanentDelete()
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.totalCount)

        // Partial keeps only failed IDs and removes deleted ones from DB
        deleter.result = DeleteResult.PartialSuccess(failedIds = listOf("n1"))
        var freedBytes = 0L
        viewModel.confirmPermanentDelete { freedBytes = it }
        advanceUntilIdle()

        assertEquals(3_000L, freedBytes)
        assertFalse(statusRepo.statuses.containsKey("d1"))
        assertEquals(ClassificationDecision.IN_TRASH, statusRepo.statuses["n1"])
        assertEquals(1, viewModel.uiState.value.totalCount)

        // Success clears remaining
        deleter.result = DeleteResult.Success
        viewModel.confirmPermanentDelete { freedBytes = it }
        advanceUntilIdle()

        assertEquals(1_500L, freedBytes)
        assertFalse(statusRepo.statuses.containsKey("n1"))
        assertEquals(0, viewModel.uiState.value.totalCount)
        assertEquals(3, deleter.permanentDeletedBatches.size)
    }
}
