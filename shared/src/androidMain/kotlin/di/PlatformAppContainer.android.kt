package di

import android.content.Context
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import data.GalleryRepositoryAndroid
import data.PhotoDeleterAndroid
import db.DatabaseDriverFactoryAndroid

fun createAndroidAppContainer(
    context: Context,
    photoDeleter: PhotoDeleterAndroid = PhotoDeleterAndroid(context),
): AppContainer {
    val appContext = context.applicationContext
    return AppContainer(
        galleryRepository = GalleryRepositoryAndroid(appContext),
        photoDeleter = photoDeleter,
        driverFactory = DatabaseDriverFactoryAndroid(appContext),
        onPreloadUris = { uris ->
            val loader = SingletonImageLoader.get(appContext)
            uris.forEach { uri ->
                val request = ImageRequest.Builder(appContext)
                    .data(uri)
                    .size(1080)
                    .build()
                loader.enqueue(request)
            }
        },
    )
}
