package presentation

import data.GalleryRepository
import db.PhotoStatusRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import model.ClassificationDecision
import model.MonthGroup
import model.Photo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ClassificationViewModelTest {

    private class FakeGalleryRepository(
        var photos: List<Photo>,
    ) : GalleryRepository {
        override suspend fun getMonthGroups(): List<MonthGroup> = emptyList()
        override suspend fun getPhotosForMonth(month: Int, year: Int): List<Photo> = photos
    }

    private class FakePhotoStatusRepository : PhotoStatusRepository {
        val statuses = mutableMapOf<String, ClassificationDecision>()
        val clearedIdBatches = mutableListOf<List<String>>()
        val clearedMonths = mutableListOf<Pair<Int, Int>>()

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
            statuses[photoId] = decision
        }

        override suspend fun clearStatuses(photoIds: List<String>) {
            clearedIdBatches.add(photoIds)
            photoIds.forEach { statuses.remove(it) }
        }

        override suspend fun clearMonth(month: Int, year: Int) {
            clearedMonths.add(month to year)
            statuses.clear()
        }
    }

    private fun samplePhotos(): List<Photo> = listOf(
        Photo(id = "p1", uri = "uri://p1", dateTaken = 400L, sizeBytes = 1_000L),
        Photo(id = "p2", uri = "uri://p2", dateTaken = 300L, sizeBytes = 2_000L),
        Photo(id = "p3", uri = "uri://p3", dateTaken = 200L, sizeBytes = 3_000L),
        Photo(id = "p4", uri = "uri://p4", dateTaken = 100L, sizeBytes = 4_000L),
    )

    @Test
    fun swipeThresholdConstantMatchesSpecification() {
        assertEquals(0.22f, ClassificationViewModel.SWIPE_THRESHOLD_FRACTION)
        assertEquals(0.10f, ClassificationViewModel.FLING_MIN_DISTANCE_FRACTION)
        assertEquals(650f, ClassificationViewModel.FLING_VELOCITY_THRESHOLD_DP_PER_SEC)
    }

    @Test
    fun resumesAtFirstUnclassifiedPhotoCleansStaleIdsAndPreloadsNextTwo() = runTest {
        val galleryRepo = FakeGalleryRepository(samplePhotos())
        val statusRepo = FakePhotoStatusRepository().apply {
            statuses["p1"] = ClassificationDecision.DELETE
            statuses["stale_deleted_externally"] = ClassificationDecision.KEEP
        }
        val preloadedBatches = mutableListOf<List<String>>()

        val viewModel = ClassificationViewModel(
            month = 5,
            year = 2026,
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            onPreloadUris = { preloadedBatches.add(it) },
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.currentIndex)
        assertEquals(4, state.totalCount)
        assertEquals("p2", state.activePhoto?.id)
        assertEquals("p3", state.nextPhoto?.id)
        assertEquals(1, state.trashCount)
        assertEquals(1_000L, state.trashBytes)
        assertEquals(0, state.keptCount)
        assertEquals(listOf("p1"), state.trashedPhotos.map { it.id })
        assertFalse(state.canUndo)
        assertFalse(state.isFinished)

        // Stale ID cleaned from repository (REQ-3.5-X1)
        assertFalse(statusRepo.statuses.containsKey("stale_deleted_externally"))
        assertTrue(statusRepo.clearedIdBatches.any { it == listOf("stale_deleted_externally") })

        // Preloads next 2 photos after activePhoto (REQ-2.1-S1)
        assertEquals(listOf("uri://p3", "uri://p4"), preloadedBatches.last())
    }

    @Test
    fun swipeAndButtonActionsProduceEquivalentResultsAndPersistImmediately() = runTest {
        val galleryRepo = FakeGalleryRepository(samplePhotos())
        val statusRepo = FakePhotoStatusRepository()

        val viewModel = ClassificationViewModel(
            month = 5,
            year = 2026,
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        viewModel.onSwipeLeft() // p1 -> DELETE
        viewModel.onDeleteButton() // p2 -> DELETE
        viewModel.onSwipeRight() // p3 -> KEEP
        viewModel.onKeepButton() // p4 -> KEEP
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isFinished)
        assertNull(state.activePhoto)
        assertNull(state.nextPhoto)
        assertEquals(4, state.currentIndex)
        assertEquals(4, state.totalCount)
        assertEquals(2, state.trashCount)
        assertEquals(3_000L, state.trashBytes)
        assertEquals(2, state.keptCount)
        assertEquals(listOf("p1", "p2"), state.trashedPhotos.map { it.id })
        assertTrue(state.canUndo)

        assertEquals(ClassificationDecision.DELETE, statusRepo.statuses["p1"])
        assertEquals(ClassificationDecision.DELETE, statusRepo.statuses["p2"])
        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["p3"])
        assertEquals(ClassificationDecision.KEEP, statusRepo.statuses["p4"])
    }

    @Test
    fun undoRevertsMemoryAndPersistenceAndIsNoOpWhenHistoryEmpty() = runTest {
        val galleryRepo = FakeGalleryRepository(samplePhotos())
        val statusRepo = FakePhotoStatusRepository()

        val viewModel = ClassificationViewModel(
            month = 5,
            year = 2026,
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        // Empty history undo is a no-op (REQ-2.4-X1)
        val initialSnapshot = viewModel.uiState.value
        viewModel.onUndo()
        advanceUntilIdle()
        assertEquals(initialSnapshot, viewModel.uiState.value)

        // Delete p1 then undo
        viewModel.onDeleteButton()
        advanceUntilIdle()
        assertEquals("p2", viewModel.uiState.value.activePhoto?.id)
        assertEquals(1, viewModel.uiState.value.trashCount)
        assertEquals(ClassificationDecision.DELETE, statusRepo.statuses["p1"])

        viewModel.onUndo()
        advanceUntilIdle()

        val afterUndo = viewModel.uiState.value
        assertEquals("p1", afterUndo.activePhoto?.id)
        assertEquals("p2", afterUndo.nextPhoto?.id)
        assertEquals(1, afterUndo.currentIndex)
        assertEquals(0, afterUndo.trashCount)
        assertEquals(0L, afterUndo.trashBytes)
        assertFalse(afterUndo.canUndo)
        assertFalse(statusRepo.statuses.containsKey("p1"))
        assertTrue(statusRepo.clearedIdBatches.any { it == listOf("p1") })
    }

    @Test
    fun animationGuardBlocksClassificationAndFullscreenTogglesCleanly() = runTest {
        val galleryRepo = FakeGalleryRepository(samplePhotos())
        val statusRepo = FakePhotoStatusRepository()

        val viewModel = ClassificationViewModel(
            month = 5,
            year = 2026,
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        viewModel.onOpenFullscreen()
        assertTrue(viewModel.uiState.value.isFullscreenOpen)
        viewModel.onCloseFullscreen()
        assertFalse(viewModel.uiState.value.isFullscreenOpen)

        viewModel.onAnimationStarted()
        assertTrue(viewModel.uiState.value.isAnimating)
        viewModel.onDeleteButton()
        advanceUntilIdle()
        assertEquals("p1", viewModel.uiState.value.activePhoto?.id)
        assertEquals(0, viewModel.uiState.value.trashCount)

        viewModel.onAnimationFinished()
        assertFalse(viewModel.uiState.value.isAnimating)
        viewModel.onDeleteButton()
        advanceUntilIdle()
        assertEquals("p2", viewModel.uiState.value.activePhoto?.id)
        assertEquals(1, viewModel.uiState.value.trashCount)
    }

    @Test
    fun syncExternalTrashChangeAndRestartMonthUpdateState() = runTest {
        val galleryRepo = FakeGalleryRepository(samplePhotos())
        val statusRepo = FakePhotoStatusRepository()

        val viewModel = ClassificationViewModel(
            month = 5,
            year = 2026,
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        viewModel.onDeleteButton() // p1 -> DELETE
        viewModel.onDeleteButton() // p2 -> DELETE
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.trashCount)

        // Simulate TrashSummaryViewModel recovering p1 and deleting p2 from device
        statusRepo.statuses["p1"] = ClassificationDecision.KEEP
        statusRepo.statuses.remove("p2")
        galleryRepo.photos = samplePhotos().filterNot { it.id == "p2" }

        viewModel.syncExternalTrashChange()
        advanceUntilIdle()

        val synced = viewModel.uiState.value
        assertEquals(3, synced.totalCount)
        assertEquals(0, synced.trashCount)
        assertEquals(1, synced.keptCount)
        assertEquals("p3", synced.activePhoto?.id)

        viewModel.restartMonth()
        advanceUntilIdle()

        val restarted = viewModel.uiState.value
        assertEquals(3, restarted.totalCount)
        assertEquals(0, restarted.keptCount)
        assertEquals(0, restarted.trashCount)
        assertEquals("p1", restarted.activePhoto?.id)
        assertFalse(restarted.canUndo)
        assertTrue(statusRepo.clearedMonths.contains(5 to 2026))
    }
}
