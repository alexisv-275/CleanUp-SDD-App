package di

import com.aletsis.cleanup.db.CleanUpDatabase
import data.GalleryRepository
import data.PhotoDeleter
import db.DatabaseDriverFactory
import db.PhotoStatusRepository
import db.PhotoStatusRepositoryImpl
import presentation.ClassificationViewModel
import presentation.GalleryViewModel
import presentation.GlobalTrashViewModel
import presentation.TrashSummaryViewModel

class AppContainer(
    val galleryRepository: GalleryRepository,
    val photoDeleter: PhotoDeleter,
    driverFactory: DatabaseDriverFactory,
    private val onPreloadUris: (List<String>) -> Unit = {},
) {
    private val database: CleanUpDatabase by lazy {
        CleanUpDatabase(driverFactory.createDriver())
    }

    val photoStatusRepository: PhotoStatusRepository by lazy {
        PhotoStatusRepositoryImpl(database.photo_statusQueries)
    }

    fun createGalleryViewModel(): GalleryViewModel = GalleryViewModel(
        galleryRepository = galleryRepository,
        statusRepository = photoStatusRepository,
    )

    fun createClassificationViewModel(
        month: Int,
        year: Int,
    ): ClassificationViewModel = ClassificationViewModel(
        month = month,
        year = year,
        galleryRepository = galleryRepository,
        statusRepository = photoStatusRepository,
        onPreloadUris = onPreloadUris,
    )

    fun createTrashSummaryViewModel(): TrashSummaryViewModel = TrashSummaryViewModel(
        photoDeleter = photoDeleter,
        statusRepository = photoStatusRepository,
    )

    fun createGlobalTrashViewModel(): GlobalTrashViewModel = GlobalTrashViewModel(
        galleryRepository = galleryRepository,
        photoDeleter = photoDeleter,
        statusRepository = photoStatusRepository,
    )
}
