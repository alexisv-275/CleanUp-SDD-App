package presentation

import androidx.lifecycle.ViewModel
import data.GalleryRepository
import db.PhotoStatusRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import model.ClassificationDecision
import model.MonthGroup

data class MonthSummaryUi(
    val month: Int,
    val year: Int,
    val latestPhotoUri: String?,
    val totalPhotos: Int,
    val reviewedCount: Int,
    val trashedCount: Int,
    val totalSizeBytes: Long,
    val trashedSizeBytes: Long,
    val progressPercent: Int,
    val isCompleted: Boolean,
)

data class GalleryUiState(
    val isLoading: Boolean = false,
    val months: List<MonthSummaryUi> = emptyList(),
    val totalPhotosCount: Int = 0,
    val totalReviewedCount: Int = 0,
    val totalTrashedCount: Int = 0,
    val totalTrashedBytes: Long = 0L,
    val errorMessage: String? = null,
)

class GalleryViewModel(
    private val galleryRepository: GalleryRepository,
    private val statusRepository: PhotoStatusRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val _uiState = MutableStateFlow(GalleryUiState(isLoading = true))
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        scope.launch {
            loadGallery()
        }
    }

    fun resetMonth(month: Int, year: Int) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                statusRepository.clearMonth(month = month, year = year)
                loadGallery()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to reset month",
                    )
                }
            }
        }
    }

    private suspend fun loadGallery() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            val groups = galleryRepository.getMonthGroups()
            val statuses = statusRepository.getAllStatuses()
            val summaries = groups
                .sortedWith(compareByDescending<MonthGroup> { it.year }.thenByDescending { it.month })
                .map { group -> group.toSummaryUi(statuses) }

            val globalTrashedPhotos = groups
                .flatMap { it.photos }
                .filter { photo -> statuses[photo.id] == ClassificationDecision.IN_TRASH }

            _uiState.value = GalleryUiState(
                isLoading = false,
                months = summaries,
                totalPhotosCount = summaries.sumOf { it.totalPhotos },
                totalReviewedCount = summaries.sumOf { it.reviewedCount },
                totalTrashedCount = globalTrashedPhotos.size,
                totalTrashedBytes = globalTrashedPhotos.sumOf { it.sizeBytes },
                errorMessage = null,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load gallery",
                )
            }
        }
    }

    private fun MonthGroup.toSummaryUi(
        statuses: Map<String, ClassificationDecision>,
    ): MonthSummaryUi {
        val totalPhotos = photos.size
        val reviewedCount = photos.count { photo -> statuses.containsKey(photo.id) }
        val trashedPhotos = photos.filter { photo ->
            statuses[photo.id] == ClassificationDecision.DELETE
        }
        val trashedCount = trashedPhotos.size
        val totalSizeBytes = photos.sumOf { it.sizeBytes }
        val trashedSizeBytes = trashedPhotos.sumOf { it.sizeBytes }
        val progressPercent = if (totalPhotos == 0) {
            0
        } else {
            ((reviewedCount * 100) / totalPhotos).coerceIn(0, 100)
        }
        val latestPhotoUri = photos.maxByOrNull { it.dateTaken }?.uri ?: photos.firstOrNull()?.uri

        return MonthSummaryUi(
            month = month,
            year = year,
            latestPhotoUri = latestPhotoUri,
            totalPhotos = totalPhotos,
            reviewedCount = reviewedCount,
            trashedCount = trashedCount,
            totalSizeBytes = totalSizeBytes,
            trashedSizeBytes = trashedSizeBytes,
            progressPercent = progressPercent,
            isCompleted = totalPhotos > 0 && reviewedCount >= totalPhotos && trashedCount == 0,
        )
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
