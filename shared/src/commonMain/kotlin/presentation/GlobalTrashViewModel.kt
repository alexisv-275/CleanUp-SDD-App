package presentation

import androidx.lifecycle.ViewModel
import data.GalleryRepository
import data.PhotoDeleter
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
import model.DeleteResult
import model.MonthGroup
import model.Photo

data class TrashMonthSection(
    val month: Int,
    val year: Int,
    val photos: List<Photo>,
)

data class GlobalTrashUiState(
    val isLoading: Boolean = true,
    val sections: List<TrashMonthSection> = emptyList(),
    val totalCount: Int = 0,
    val totalBytes: Long = 0L,
    val isDeleting: Boolean = false,
    val canConfirmDelete: Boolean = false,
    val canRecoverAll: Boolean = false,
    val errorMessage: String? = null,
)

class GlobalTrashViewModel(
    private val galleryRepository: GalleryRepository,
    private val photoDeleter: PhotoDeleter,
    private val statusRepository: PhotoStatusRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val _uiState = MutableStateFlow(GlobalTrashUiState())
    val uiState: StateFlow<GlobalTrashUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        scope.launch {
            loadTrashedSections()
        }
    }

    fun recoverPhoto(photoId: String, month: Int, year: Int) {
        if (_uiState.value.isDeleting) return
        scope.launch {
            try {
                statusRepository.saveStatus(
                    photoId = photoId,
                    month = month,
                    year = year,
                    decision = ClassificationDecision.KEEP,
                )
                val updatedSections = _uiState.value.sections
                    .mapNotNull { section ->
                        val remaining = section.photos.filterNot { it.id == photoId }
                        if (remaining.isEmpty()) null else section.copy(photos = remaining)
                    }
                publishSections(updatedSections)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Failed to recover photo")
                }
            }
        }
    }

    fun recoverAll() {
        val current = _uiState.value
        if (current.isDeleting || current.sections.isEmpty()) return

        scope.launch {
            try {
                for (section in current.sections) {
                    for (photo in section.photos) {
                        statusRepository.saveStatus(
                            photoId = photo.id,
                            month = section.month,
                            year = section.year,
                            decision = ClassificationDecision.KEEP,
                        )
                    }
                }
                publishSections(emptyList())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Failed to recover all photos")
                }
                loadTrashedSections()
            }
        }
    }

    fun confirmPermanentDelete(onCompleted: (freedBytes: Long) -> Unit = {}) {
        val current = _uiState.value
        if (current.isDeleting || current.sections.isEmpty()) return

        val allPhotos = current.sections.flatMap { it.photos }
        val photoIds = allPhotos.map { it.id }

        scope.launch {
            _uiState.update {
                it.copy(
                    isDeleting = true,
                    canConfirmDelete = false,
                    canRecoverAll = false,
                    errorMessage = null,
                )
            }
            try {
                when (val result = photoDeleter.requestPermanentDelete(photoIds)) {
                    DeleteResult.Success -> {
                        statusRepository.clearStatuses(photoIds)
                        val freedBytes = allPhotos.sumOf { it.sizeBytes }
                        publishSections(emptyList(), isDeleting = false)
                        onCompleted(freedBytes)
                    }

                    is DeleteResult.PartialSuccess -> {
                        val failedSet = result.failedIds.toHashSet()
                        val deletedPhotos = allPhotos.filter { it.id !in failedSet }
                        val deletedIds = deletedPhotos.map { it.id }
                        if (deletedIds.isNotEmpty()) {
                            statusRepository.clearStatuses(deletedIds)
                        }
                        val remainingSections = _uiState.value.sections
                            .mapNotNull { section ->
                                val remaining = section.photos.filter { it.id in failedSet }
                                if (remaining.isEmpty()) null else section.copy(photos = remaining)
                            }
                        publishSections(
                            sections = remainingSections,
                            isDeleting = false,
                            errorMessage = if (remainingSections.isNotEmpty()) {
                                "Some photos could not be deleted"
                            } else {
                                null
                            },
                        )
                        if (deletedPhotos.isNotEmpty()) {
                            onCompleted(deletedPhotos.sumOf { it.sizeBytes })
                        }
                    }

                    DeleteResult.Cancelled -> {
                        publishSections(_uiState.value.sections, isDeleting = false)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                publishSections(
                    sections = _uiState.value.sections,
                    isDeleting = false,
                    errorMessage = e.message ?: "Failed to delete photos",
                )
            }
        }
    }

    private suspend fun loadTrashedSections() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            val groups = galleryRepository.getMonthGroups()
            val statuses = statusRepository.getAllStatuses()

            val sections = groups
                .sortedWith(compareByDescending<MonthGroup> { it.year }.thenByDescending { it.month })
                .mapNotNull { group ->
                    val trashed = group.photos
                        .filter { statuses[it.id] == ClassificationDecision.IN_TRASH }
                        .sortedByDescending { it.dateTaken }
                    if (trashed.isEmpty()) {
                        null
                    } else {
                        TrashMonthSection(
                            month = group.month,
                            year = group.year,
                            photos = trashed,
                        )
                    }
                }

            publishSections(sections, isLoading = false, isDeleting = false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isDeleting = false,
                    errorMessage = e.message ?: "Failed to load trash bin",
                )
            }
        }
    }

    private fun publishSections(
        sections: List<TrashMonthSection>,
        isLoading: Boolean = false,
        isDeleting: Boolean = _uiState.value.isDeleting,
        errorMessage: String? = null,
    ) {
        val totalCount = sections.sumOf { it.photos.size }
        val totalBytes = sections.sumOf { section -> section.photos.sumOf { it.sizeBytes } }
        val hasItems = totalCount > 0

        _uiState.value = GlobalTrashUiState(
            isLoading = isLoading,
            sections = sections,
            totalCount = totalCount,
            totalBytes = totalBytes,
            isDeleting = isDeleting,
            canConfirmDelete = hasItems && !isDeleting,
            canRecoverAll = hasItems && !isDeleting,
            errorMessage = errorMessage,
        )
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
