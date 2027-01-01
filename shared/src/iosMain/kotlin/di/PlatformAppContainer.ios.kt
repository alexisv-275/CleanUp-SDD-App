package di

import data.GalleryRepositoryIos
import data.PhotoDeleterIos
import db.DatabaseDriverFactoryIos

fun createIosAppContainer(): AppContainer = AppContainer(
    galleryRepository = GalleryRepositoryIos(),
    photoDeleter = PhotoDeleterIos(),
    driverFactory = DatabaseDriverFactoryIos(),
)
