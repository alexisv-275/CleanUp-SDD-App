package presentation

import data.PhotoDeleter
import db.PhotoStatusRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import model.ClassificationDecision
import model.DeleteResult
import model.Photo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TrashSummaryViewModelTest {

    private class FakePhotoDeleter(
        var result: DeleteResult = DeleteResult.Success,
        var gate: CompletableDeferred<Unit>? = null,
    ) : PhotoDeleter {
        var callCount: Int = 0
        val requestedBatches = mutableListOf<List<String>>()

        override suspend fun requestBatchDelete(photoIds: List<String>): DeleteResult {
            callCount++
            requestedBatches.add(photoIds)
            gate?.await()
            return result
        }
    }

    private class FakePhotoStatusRepository : PhotoStatusRepository {
        val statuses = mutableMapOf<String, ClassificationDecision>()
        val clearedBatches = mutableListOf<List<String>>()
        var failOnSavePhotoId: String? = null

        override suspend fun getStatusesForMonth(month: Int, year: Int): Map<String, ClassificationDecision> =
            statuses.toMap()

        override suspend fun getAllStatuses(): Map<String, ClassificationDecision> =
            statuses.toMap()

        override suspend fun saveStatus(
            photoId: String,
            month: Int,
            year: Int,
            decision: ClassificationDecision,
        ) {
            if (photoId == failOnSavePhotoId) {
                throw IllegalStateException("DB write failed")
            }
            statuses[photoId] = decision
        }

        override suspend fun clearStatuses(photoIds: List<String>) {
            clearedBatches.add(photoIds)
            photoIds.forEach { statuses.remove(it) }
        }

        override suspend fun clearMonth(month: Int, year: Int) {
            statuses.clear()
        }
    }

    private fun sampleTrashed(): List<Photo> = listOf(
        Photo(id = "p1", uri = "uri://p1", dateTaken = 300L, sizeBytes = 1_500L),
        Photo(id = "p2", uri = "uri://p2", dateTaken = 200L, sizeBytes = 2_500L),
        Photo(id = "p3", uri = "uri://p3", dateTaken = 100L, sizeBytes = 3_000L),
    )

    @Test
    fun recoverPhotoUpdatesCountBytesStatusAndDisablesButtonsWhenEmpty() = runTest {
        val deleter = FakePhotoDeleter()
        val statusRepo = FakePhotoStatusRepository().apply {
            statuses["p1"] = ClassificationDecision.DELETE
            statuses["p2"] = ClassificationDecision.DELETE
        }
        val viewModel = TrashSummaryViewModel(
            photoDeleter = deleter,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        viewModel.setTrashedPhotos(month = 5, year = 2026, photos = sampleTrashed().take(2))

        assertEquals(2, viewModel.uiState.value.trashedPhotos.size)
        assertEquals(4_000L, viewModel.uiState.value.totalBytes)
        assertTrue(viewModel.uiState.value.canConfirmTrash)
        assertTrue(viewModel.uiState.value.canRecoverAll)

        viewModel.recoverPhoto("p1")
        advanceUntilIdle()

        assertEquals(listOf("p2"), viewModel.uiState.value.trashedPhotos.map { it.id })
        assertEquals(2_500L, viewModel.uiState.value.totalBytes)
        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["p1"])
        assertTrue(viewModel.uiState.value.canConfirmTrash)

        viewModel.recoverPhoto("p2")
        advanceUntilIdle()

        val emptyState = viewModel.uiState.value
        assertTrue(emptyState.trashedPhotos.isEmpty())
        assertEquals(0L, emptyState.totalBytes)
        assertFalse(emptyState.canConfirmTrash)
        assertFalse(emptyState.canRecoverAll)
        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["p2"])
    }

    @Test
    fun recoverAllSavesKeepForAllAndHandlesErrorWithoutLosingList() = runTest {
        val deleter = FakePhotoDeleter()
        val statusRepo = FakePhotoStatusRepository().apply {
            statuses["p1"] = ClassificationDecision.DELETE
            statuses["p2"] = ClassificationDecision.DELETE
            failOnSavePhotoId = "p2"
        }
        val viewModel = TrashSummaryViewModel(
            photoDeleter = deleter,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        viewModel.setTrashedPhotos(month = 5, year = 2026, photos = sampleTrashed().take(2))

        // Fails mid-way -> keeps list intact & rolls back p1 (REQ-3.4-X1)
        viewModel.recoverAll()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.trashedPhotos.size)
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals(ClassificationDecision.DELETE, statusRepo.statuses["p1"])

        // Retry after clearing error -> succeeds
        statusRepo.failOnSavePhotoId = null
        viewModel.recoverAll()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.trashedPhotos.isEmpty())
        assertEquals(0L, state.totalBytes)
        assertFalse(state.canConfirmTrash)
        assertFalse(state.canRecoverAll)
        assertNull(state.errorMessage)
        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["p1"])
        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["p2"])
    }

    @Test
    fun confirmMoveToTrashSuccessClearsListAndStatusesAndInvokesCallback() = runTest {
        val deleter = FakePhotoDeleter(result = DeleteResult.Success)
        val statusRepo = FakePhotoStatusRepository().apply {
            sampleTrashed().forEach { statuses[it.id] = ClassificationDecision.DELETE }
        }
        val viewModel = TrashSummaryViewModel(
            photoDeleter = deleter,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        viewModel.setTrashedPhotos(month = 5, year = 2026, photos = sampleTrashed())

        var callbackFreedBytes: Long? = null
        viewModel.confirmMoveToTrash { freed -> callbackFreedBytes = freed }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.trashedPhotos.isEmpty())
        assertEquals(0L, state.totalBytes)
        assertFalse(state.isDeleting)
        assertFalse(state.canConfirmTrash)
        assertFalse(state.canRecoverAll)
        assertEquals(7_000L, state.lastFreedBytes)
        assertEquals(7_000L, callbackFreedBytes)
        assertTrue(statusRepo.statuses.isEmpty())
        assertEquals(listOf("p1", "p2", "p3"), statusRepo.clearedBatches.single())
    }

    @Test
    fun confirmMoveToTrashCancelledKeepsListIntact() = runTest {
        val deleter = FakePhotoDeleter(result = DeleteResult.Cancelled)
        val statusRepo = FakePhotoStatusRepository().apply {
            sampleTrashed().forEach { statuses[it.id] = ClassificationDecision.DELETE }
        }
        val viewModel = TrashSummaryViewModel(
            photoDeleter = deleter,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        viewModel.setTrashedPhotos(month = 5, year = 2026, photos = sampleTrashed())

        var callbackCalled = false
        viewModel.confirmMoveToTrash { callbackCalled = true }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(3, state.trashedPhotos.size)
        assertEquals(7_000L, state.totalBytes)
        assertFalse(state.isDeleting)
        assertTrue(state.canConfirmTrash)
        assertTrue(state.canRecoverAll)
        assertNull(state.lastFreedBytes)
        assertFalse(callbackCalled)
        assertEquals(3, statusRepo.statuses.size)
        assertTrue(statusRepo.clearedBatches.isEmpty())
    }

    @Test
    fun confirmMoveToTrashPartialSuccessRetainsOnlyFailedPhotos() = runTest {
        val deleter = FakePhotoDeleter(result = DeleteResult.PartialSuccess(failedIds = listOf("p2")))
        val statusRepo = FakePhotoStatusRepository().apply {
            sampleTrashed().forEach { statuses[it.id] = ClassificationDecision.DELETE }
        }
        val viewModel = TrashSummaryViewModel(
            photoDeleter = deleter,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        viewModel.setTrashedPhotos(month = 5, year = 2026, photos = sampleTrashed())

        viewModel.confirmMoveToTrash()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf("p2"), state.trashedPhotos.map { it.id })
        assertEquals(2_500L, state.totalBytes)
        assertFalse(state.isDeleting)
        assertTrue(state.canConfirmTrash)
        assertTrue(state.canRecoverAll)
        assertEquals(4_500L, state.lastFreedBytes)
        assertNotNull(state.errorMessage)
        assertEquals(listOf("p1", "p3"), statusRepo.clearedBatches.single())
        assertEquals(ClassificationDecision.DELETE, statusRepo.statuses["p2"])
        assertFalse(statusRepo.statuses.containsKey("p1"))
        assertFalse(statusRepo.statuses.containsKey("p3"))
    }

    @Test
    fun duplicateConfirmCallsWhileDeletingAreIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        val deleter = FakePhotoDeleter(result = DeleteResult.Success, gate = gate)
        val statusRepo = FakePhotoStatusRepository()
        val viewModel = TrashSummaryViewModel(
            photoDeleter = deleter,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        viewModel.setTrashedPhotos(month = 5, year = 2026, photos = sampleTrashed())

        viewModel.confirmMoveToTrash()
        assertTrue(viewModel.uiState.value.isDeleting)
        assertFalse(viewModel.uiState.value.canConfirmTrash)
        assertFalse(viewModel.uiState.value.canRecoverAll)

        // Second call while deleting must be ignored (REQ-3.3-S1)
        viewModel.confirmMoveToTrash()

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, deleter.callCount)
        assertFalse(viewModel.uiState.value.isDeleting)
    }
}
