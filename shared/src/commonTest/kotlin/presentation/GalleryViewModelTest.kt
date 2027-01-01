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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GalleryViewModelTest {

    private class FakeGalleryRepository(
        var groups: List<MonthGroup> = emptyList(),
        var errorToThrow: Throwable? = null,
    ) : GalleryRepository {
        override suspend fun getMonthGroups(): List<MonthGroup> {
            errorToThrow?.let { throw it }
            return groups
        }

        override suspend fun getPhotosForMonth(month: Int, year: Int): List<Photo> {
            errorToThrow?.let { throw it }
            return groups.firstOrNull { it.month == month && it.year == year }?.photos.orEmpty()
        }
    }

    private class FakePhotoStatusRepository : PhotoStatusRepository {
        private data class Entry(
            val month: Int,
            val year: Int,
            val decision: ClassificationDecision,
        )

        private val entries = mutableMapOf<String, Entry>()

        fun seed(photoId: String, month: Int, year: Int, decision: ClassificationDecision) {
            entries[photoId] = Entry(month, year, decision)
        }

        override suspend fun getStatusesForMonth(month: Int, year: Int): Map<String, ClassificationDecision> =
            entries.filterValues { it.month == month && it.year == year }.mapValues { it.value.decision }

        override suspend fun getAllStatuses(): Map<String, ClassificationDecision> =
            entries.mapValues { it.value.decision }

        override suspend fun saveStatus(
            photoId: String,
            month: Int,
            year: Int,
            decision: ClassificationDecision,
        ) {
            entries[photoId] = Entry(month, year, decision)
        }

        override suspend fun clearStatuses(photoIds: List<String>) {
            photoIds.forEach { entries.remove(it) }
        }

        override suspend fun clearMonth(month: Int, year: Int) {
            val keysToRemove = entries.filterValues { it.month == month && it.year == year }.keys.toList()
            keysToRemove.forEach { entries.remove(it) }
        }
    }

    @Test
    fun loadsMonthsDescendingAndComputesProgressAndTotals() = runTest {
        val aprilPhotos = listOf(
            Photo(id = "a1", uri = "uri://a1", dateTaken = 200L, sizeBytes = 1_000L),
            Photo(id = "a2", uri = "uri://a2", dateTaken = 100L, sizeBytes = 2_000L),
        )
        val mayPhotos = listOf(
            Photo(id = "m1", uri = "uri://m1", dateTaken = 500L, sizeBytes = 3_000L),
            Photo(id = "m2", uri = "uri://m2", dateTaken = 400L, sizeBytes = 4_000L),
            Photo(id = "m3", uri = "uri://m3", dateTaken = 300L, sizeBytes = 5_000L),
            Photo(id = "m4", uri = "uri://m4", dateTaken = 250L, sizeBytes = 6_000L),
        )
        val galleryRepo = FakeGalleryRepository(
            groups = listOf(
                MonthGroup(month = 4, year = 2026, photos = aprilPhotos, reviewedCount = 0),
                MonthGroup(month = 5, year = 2026, photos = mayPhotos, reviewedCount = 0),
            ),
        )
        val statusRepo = FakePhotoStatusRepository().apply {
            seed("a1", 4, 2026, ClassificationDecision.KEEP)
            seed("a2", 4, 2026, ClassificationDecision.DELETE)
            seed("m1", 5, 2026, ClassificationDecision.KEEP)
            seed("m2", 5, 2026, ClassificationDecision.DELETE)
        }

        val viewModel = GalleryViewModel(
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(2, state.months.size)

        // May 2026 first (descending)
        val may = state.months[0]
        assertEquals(5, may.month)
        assertEquals(2026, may.year)
        assertEquals("uri://m1", may.latestPhotoUri)
        assertEquals(4, may.totalPhotos)
        assertEquals(2, may.reviewedCount)
        assertEquals(1, may.trashedCount)
        assertEquals(18_000L, may.totalSizeBytes)
        assertEquals(4_000L, may.trashedSizeBytes)
        assertEquals(50, may.progressPercent)
        assertFalse(may.isCompleted)

        // April 2026 second (all reviewed, but 1 photo still pending in trash -> NOT completed)
        val april = state.months[1]
        assertEquals(4, april.month)
        assertEquals(2026, april.year)
        assertEquals("uri://a1", april.latestPhotoUri)
        assertEquals(2, april.totalPhotos)
        assertEquals(2, april.reviewedCount)
        assertEquals(1, april.trashedCount)
        assertEquals(3_000L, april.totalSizeBytes)
        assertEquals(2_000L, april.trashedSizeBytes)
        assertEquals(100, april.progressPercent)
        assertFalse(april.isCompleted)

        // Global summary counts ONLY confirmed IN_TRASH photos (not pending DELETE inside months)
        assertEquals(6, state.totalPhotosCount)
        assertEquals(4, state.totalReviewedCount)
        assertEquals(0, state.totalTrashedCount)
        assertEquals(0L, state.totalTrashedBytes)
    }

    @Test
    fun inTrashPhotosCountInGlobalHeaderAndAllowMonthToComplete() = runTest {
        val aprilPhotos = listOf(
            Photo(id = "a1", uri = "uri://a1", dateTaken = 200L, sizeBytes = 1_000L),
            Photo(id = "a2", uri = "uri://a2", dateTaken = 100L, sizeBytes = 2_000L),
        )
        val galleryRepo = FakeGalleryRepository(
            groups = listOf(
                MonthGroup(month = 4, year = 2026, photos = aprilPhotos, reviewedCount = 0),
            ),
        )
        val statusRepo = FakePhotoStatusRepository().apply {
            seed("a1", 4, 2026, ClassificationDecision.KEEP)
            seed("a2", 4, 2026, ClassificationDecision.IN_TRASH)
        }

        val viewModel = GalleryViewModel(
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val april = state.months.single()
        assertEquals(0, april.trashedCount)
        assertTrue(april.isCompleted)
        assertEquals(1, state.totalTrashedCount)
        assertEquals(2_000L, state.totalTrashedBytes)
    }

    @Test
    fun resetMonthClearsOnlyTargetMonthAndRefreshesState() = runTest {
        val aprilPhotos = listOf(
            Photo(id = "a1", uri = "uri://a1", dateTaken = 200L, sizeBytes = 1_000L),
            Photo(id = "a2", uri = "uri://a2", dateTaken = 100L, sizeBytes = 2_000L),
        )
        val mayPhotos = listOf(
            Photo(id = "m1", uri = "uri://m1", dateTaken = 500L, sizeBytes = 3_000L),
        )
        val galleryRepo = FakeGalleryRepository(
            groups = listOf(
                MonthGroup(month = 5, year = 2026, photos = mayPhotos, reviewedCount = 0),
                MonthGroup(month = 4, year = 2026, photos = aprilPhotos, reviewedCount = 0),
            ),
        )
        val statusRepo = FakePhotoStatusRepository().apply {
            seed("a1", 4, 2026, ClassificationDecision.KEEP)
            seed("a2", 4, 2026, ClassificationDecision.DELETE)
            seed("m1", 5, 2026, ClassificationDecision.KEEP)
        }

        val viewModel = GalleryViewModel(
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        viewModel.resetMonth(month = 4, year = 2026)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        val may = state.months.first { it.month == 5 }
        val april = state.months.first { it.month == 4 }

        assertEquals(1, may.reviewedCount)
        assertTrue(may.isCompleted)

        assertEquals(0, april.reviewedCount)
        assertEquals(0, april.trashedCount)
        assertEquals(0, april.progressPercent)
        assertFalse(april.isCompleted)
        assertEquals(1, state.totalReviewedCount)
        assertEquals(0, state.totalTrashedCount)
        assertEquals(0L, state.totalTrashedBytes)
    }

    @Test
    fun handlesRepositoryExceptionWithoutCrashingAndRecoversOnRefresh() = runTest {
        val galleryRepo = FakeGalleryRepository(
            errorToThrow = IllegalStateException("Storage unavailable"),
        )
        val statusRepo = FakePhotoStatusRepository()

        val viewModel = GalleryViewModel(
            galleryRepository = galleryRepo,
            statusRepository = statusRepo,
            dispatcher = StandardTestDispatcher(testScheduler),
        )
        advanceUntilIdle()

        val errorState = viewModel.uiState.value
        assertFalse(errorState.isLoading)
        assertNotNull(errorState.errorMessage)
        assertEquals("Storage unavailable", errorState.errorMessage)

        galleryRepo.errorToThrow = null
        galleryRepo.groups = listOf(
            MonthGroup(
                month = 5,
                year = 2026,
                photos = listOf(Photo("p1", "uri://p1", 100L, 500L)),
                reviewedCount = 0,
            ),
        )
        viewModel.refresh()
        advanceUntilIdle()

        val recovered = viewModel.uiState.value
        assertFalse(recovered.isLoading)
        assertNull(recovered.errorMessage)
        assertEquals(1, recovered.months.size)
        assertEquals(1, recovered.totalPhotosCount)
    }
}
