package presentation

import androidx.lifecycle.ViewModel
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
import model.Photo

data class TrashSummaryUiState(
    val trashedPhotos: List<Photo> = emptyList(),
    val totalBytes: Long = 0L,
    val isDeleting: Boolean = false,
    val canConfirmTrash: Boolean = false,
    val canRecoverAll: Boolean = false,
    val lastFreedBytes: Long? = null,
    val errorMessage: String? = null,
)

class TrashSummaryViewModel(
    private val photoDeleter: PhotoDeleter,
    private val statusRepository: PhotoStatusRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val _uiState = MutableStateFlow(TrashSummaryUiState())
    val uiState: StateFlow<TrashSummaryUiState> = _uiState.asStateFlow()

    private var currentMonth: Int = 0
    private var currentYear: Int = 0

    fun setTrashedPhotos(month: Int, year: Int, photos: List<Photo>) {
        currentMonth = month
        currentYear = year
        val isDeleting = _uiState.value.isDeleting
        _uiState.value = TrashSummaryUiState(
            trashedPhotos = photos,
            totalBytes = photos.sumOf { it.sizeBytes },
            isDeleting = isDeleting,
            canConfirmTrash = photos.isNotEmpty() && !isDeleting,
            canRecoverAll = photos.isNotEmpty() && !isDeleting,
            lastFreedBytes = null,
            errorMessage = null,
        )
    }

    fun recoverPhoto(photoId: String) {
        val current = _uiState.value
        if (current.isDeleting) return
        if (current.trashedPhotos.none { it.id == photoId }) return

        scope.launch {
            try {
                statusRepository.saveStatus(
                    photoId = photoId,
                    month = currentMonth,
                    year = currentYear,
                    decision = ClassificationDecision.KEEP,
                )
                val updatedPhotos = _uiState.value.trashedPhotos.filterNot { it.id == photoId }
                _uiState.update { state ->
                    state.copy(
                        trashedPhotos = updatedPhotos,
                        totalBytes = updatedPhotos.sumOf { it.sizeBytes },
                        canConfirmTrash = updatedPhotos.isNotEmpty() && !state.isDeleting,
                        canRecoverAll = updatedPhotos.isNotEmpty() && !state.isDeleting,
                        errorMessage = null,
                    )
                }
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
        if (current.isDeleting) return
        val photosToRecover = current.trashedPhotos
        if (photosToRecover.isEmpty()) return

        scope.launch {
            val savedIds = mutableListOf<String>()
            try {
                for (photo in photosToRecover) {
                    statusRepository.saveStatus(
                        photoId = photo.id,
                        month = currentMonth,
                        year = currentYear,
                        decision = ClassificationDecision.KEEP,
                    )
                    savedIds.add(photo.id)
                }
                _uiState.update { state ->
                    state.copy(
                        trashedPhotos = emptyList(),
                        totalBytes = 0L,
                        canConfirmTrash = false,
                        canRecoverAll = false,
                        errorMessage = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                for (id in savedIds) {
                    runCatching {
                        statusRepository.saveStatus(
                            photoId = id,
                            month = currentMonth,
                            year = currentYear,
                            decision = ClassificationDecision.DELETE,
                        )
                    }
                }
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Failed to recover all photos")
                }
            }
        }
    }

    fun confirmMoveToTrash(onCompleted: (freedBytes: Long) -> Unit = {}) {
        val current = _uiState.value
        if (current.isDeleting) return
        val photosToDelete = current.trashedPhotos
        if (photosToDelete.isEmpty()) return

        _uiState.update {
            it.copy(
                isDeleting = true,
                canConfirmTrash = false,
                canRecoverAll = false,
                errorMessage = null,
            )
        }

        scope.launch {
            val movedIds = mutableListOf<String>()
            try {
                for (photo in photosToDelete) {
                    statusRepository.saveStatus(
                        photoId = photo.id,
                        month = currentMonth,
                        year = currentYear,
                        decision = ClassificationDecision.IN_TRASH,
                    )
                    movedIds.add(photo.id)
                }
                val movedBytes = photosToDelete.sumOf { it.sizeBytes }
                _uiState.value = TrashSummaryUiState(
                    trashedPhotos = emptyList(),
                    totalBytes = 0L,
                    isDeleting = false,
                    canConfirmTrash = false,
                    canRecoverAll = false,
                    lastFreedBytes = movedBytes,
                    errorMessage = null,
                )
                onCompleted(movedBytes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                for (id in movedIds) {
                    runCatching {
                        statusRepository.saveStatus(
                            photoId = id,
                            month = currentMonth,
                            year = currentYear,
                            decision = ClassificationDecision.DELETE,
                        )
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        isDeleting = false,
                        canConfirmTrash = state.trashedPhotos.isNotEmpty(),
                        canRecoverAll = state.trashedPhotos.isNotEmpty(),
                        errorMessage = e.message ?: "Failed to send photos to trash bin",
                    )
                }
            }
        }
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
