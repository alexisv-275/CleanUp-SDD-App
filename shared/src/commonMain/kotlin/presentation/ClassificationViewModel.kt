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
import model.Photo

data class ClassificationUiState(
    val month: Int,
    val year: Int,
    val isLoading: Boolean = true,
    val currentIndex: Int = 0,
    val totalCount: Int = 0,
    val activePhoto: Photo? = null,
    val nextPhoto: Photo? = null,
    val canUndo: Boolean = false,
    val trashCount: Int = 0,
    val trashBytes: Long = 0L,
    val keptCount: Int = 0,
    val trashedPhotos: List<Photo> = emptyList(),
    val isFullscreenOpen: Boolean = false,
    val isFinished: Boolean = false,
    val isAnimating: Boolean = false,
    val errorMessage: String? = null,
)

class ClassificationViewModel(
    private val month: Int,
    private val year: Int,
    private val galleryRepository: GalleryRepository,
    private val statusRepository: PhotoStatusRepository,
    private val onPreloadUris: (List<String>) -> Unit = {},
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel() {

    private data class HistoryEntry(
        val photoId: String,
        val decision: ClassificationDecision,
    )

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val _uiState = MutableStateFlow(ClassificationUiState(month = month, year = year))
    val uiState: StateFlow<ClassificationUiState> = _uiState.asStateFlow()

    private var allPhotos: List<Photo> = emptyList()
    private val statusById: MutableMap<String, ClassificationDecision> = mutableMapOf()
    private val undoHistory: ArrayDeque<HistoryEntry> = ArrayDeque()

    init {
        scope.launch {
            loadMonthInternal(preserveHistory = false)
        }
    }

    fun onSwipeLeft() = classifyActive(ClassificationDecision.DELETE)

    fun onDeleteButton() = classifyActive(ClassificationDecision.DELETE)

    fun onSwipeRight() = classifyActive(ClassificationDecision.KEEP)

    fun onKeepButton() = classifyActive(ClassificationDecision.KEEP)

    fun onUndo() {
        val current = _uiState.value
        if (current.isLoading || current.isAnimating) return
        val last = undoHistory.removeLastOrNull() ?: return

        statusById.remove(last.photoId)
        publishState(isLoading = false, errorMessage = null)

        scope.launch {
            try {
                statusRepository.clearStatuses(listOf(last.photoId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                statusById[last.photoId] = last.decision
                undoHistory.addLast(last)
                publishState(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to undo decision",
                )
            }
        }
    }

    fun onOpenFullscreen() {
        if (_uiState.value.activePhoto == null) return
        _uiState.update { it.copy(isFullscreenOpen = true) }
    }

    fun onCloseFullscreen() {
        _uiState.update { it.copy(isFullscreenOpen = false) }
    }

    fun onAnimationStarted() {
        _uiState.update { it.copy(isAnimating = true) }
    }

    fun onAnimationFinished() {
        _uiState.update { it.copy(isAnimating = false) }
    }

    fun syncExternalTrashChange() {
        scope.launch {
            loadMonthInternal(preserveHistory = true)
        }
    }

    fun restartMonth() {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, isFullscreenOpen = false, errorMessage = null) }
            try {
                statusRepository.clearMonth(month = month, year = year)
                undoHistory.clear()
                statusById.clear()
                loadMonthInternal(preserveHistory = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to restart month",
                    )
                }
            }
        }
    }

    private fun classifyActive(decision: ClassificationDecision) {
        val current = _uiState.value
        if (current.isLoading || current.isAnimating) return
        val activePhoto = current.activePhoto ?: return

        statusById[activePhoto.id] = decision
        undoHistory.addLast(HistoryEntry(photoId = activePhoto.id, decision = decision))
        publishState(isLoading = false, errorMessage = null)

        scope.launch {
            try {
                statusRepository.saveStatus(
                    photoId = activePhoto.id,
                    month = month,
                    year = year,
                    decision = decision,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                statusById.remove(activePhoto.id)
                if (undoHistory.lastOrNull()?.photoId == activePhoto.id) {
                    undoHistory.removeLastOrNull()
                }
                publishState(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to save decision",
                )
            }
        }
    }

    private suspend fun loadMonthInternal(preserveHistory: Boolean) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            val photos = galleryRepository
                .getPhotosForMonth(month = month, year = year)
                .sortedByDescending { it.dateTaken }
            val persistedStatuses = statusRepository.getStatusesForMonth(month = month, year = year)

            val validPhotoIds = photos.mapTo(HashSet()) { it.id }
            val staleIds = persistedStatuses.keys.filter { it !in validPhotoIds }
            if (staleIds.isNotEmpty()) {
                statusRepository.clearStatuses(staleIds)
            }

            allPhotos = photos
            statusById.clear()
            persistedStatuses.forEach { (id, decision) ->
                if (id in validPhotoIds) {
                    statusById[id] = decision
                }
            }

            if (preserveHistory) {
                val retained = undoHistory.filter { entry ->
                    entry.photoId in validPhotoIds && statusById[entry.photoId] == entry.decision
                }
                undoHistory.clear()
                undoHistory.addAll(retained)
            } else {
                undoHistory.clear()
            }

            publishState(isLoading = false, errorMessage = null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load photos",
                )
            }
        }
    }

    private fun publishState(
        isLoading: Boolean,
        errorMessage: String? = _uiState.value.errorMessage,
    ) {
        val pendingPhotos = allPhotos.filter { it.id !in statusById }
        val activePhoto = pendingPhotos.firstOrNull()
        val nextPhoto = pendingPhotos.getOrNull(1)
        val trashedPhotos = allPhotos.filter { statusById[it.id] == ClassificationDecision.DELETE }
        val keptCount = allPhotos.count { statusById[it.id] == ClassificationDecision.KEEP }
        val trashCount = trashedPhotos.size
        val trashBytes = trashedPhotos.sumOf { it.sizeBytes }
        val totalCount = allPhotos.size
        val reviewedCount = keptCount + trashCount
        val currentIndex = when {
            totalCount == 0 -> 0
            activePhoto == null -> totalCount
            else -> (reviewedCount + 1).coerceAtMost(totalCount)
        }
        val isFinished = !isLoading && activePhoto == null
        val previous = _uiState.value

        _uiState.value = ClassificationUiState(
            month = month,
            year = year,
            isLoading = isLoading,
            currentIndex = currentIndex,
            totalCount = totalCount,
            activePhoto = activePhoto,
            nextPhoto = nextPhoto,
            canUndo = undoHistory.isNotEmpty(),
            trashCount = trashCount,
            trashBytes = trashBytes,
            keptCount = keptCount,
            trashedPhotos = trashedPhotos,
            isFullscreenOpen = if (activePhoto == null) false else previous.isFullscreenOpen,
            isFinished = isFinished,
            isAnimating = previous.isAnimating,
            errorMessage = errorMessage,
        )

        val urisToPreload = pendingPhotos
            .drop(1)
            .take(PRELOAD_AHEAD_COUNT)
            .map { it.uri }
        if (urisToPreload.isNotEmpty()) {
            onPreloadUris(urisToPreload)
        }
    }

    override fun onCleared() {
        allPhotos = emptyList()
        statusById.clear()
        undoHistory.clear()
        scope.cancel()
        super.onCleared()
    }

    companion object {
        const val SWIPE_THRESHOLD_FRACTION: Float = 0.22f
        const val FLING_MIN_DISTANCE_FRACTION: Float = 0.10f
        const val FLING_VELOCITY_THRESHOLD_DP_PER_SEC: Float = 650f
        const val PRELOAD_AHEAD_COUNT: Int = 2
    }
}
