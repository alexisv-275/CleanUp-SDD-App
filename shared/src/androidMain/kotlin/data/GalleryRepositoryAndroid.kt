package data

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import model.MonthGroup
import model.Photo

class GalleryRepositoryAndroid(
    private val context: Context
) : GalleryRepository {

    override suspend fun getMonthGroups(): List<MonthGroup> = withContext(Dispatchers.IO) {
        val photosByYearMonth = linkedMapOf<Pair<Int, Int>, MutableList<Photo>>()
        val calendar = Calendar.getInstance()

        queryActivePhotos { photo ->
            calendar.timeInMillis = photo.dateTaken
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1
            photosByYearMonth.getOrPut(year to month) { mutableListOf() }.add(photo)
        }

        photosByYearMonth.entries
            .map { (yearMonth, photos) ->
                val (year, month) = yearMonth
                MonthGroup(
                    month = month,
                    year = year,
                    photos = photos.sortedByDescending { it.dateTaken },
                    reviewedCount = 0
                )
            }
            .sortedWith(
                compareByDescending<MonthGroup> { it.year }
                    .thenByDescending { it.month }
            )
    }

    override suspend fun getPhotosForMonth(month: Int, year: Int): List<Photo> =
        withContext(Dispatchers.IO) {
            val result = mutableListOf<Photo>()
            val calendar = Calendar.getInstance()

            queryActivePhotos { photo ->
                calendar.timeInMillis = photo.dateTaken
                val photoYear = calendar.get(Calendar.YEAR)
                val photoMonth = calendar.get(Calendar.MONTH) + 1
                if (photoYear == year && photoMonth == month) {
                    result.add(photo)
                }
            }

            result.sortedByDescending { it.dateTaken }
        }

    private fun queryActivePhotos(onPhoto: (Photo) -> Unit) {
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.SIZE
        )

        val selection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            "${MediaStore.MediaColumns.IS_TRASHED} = 0"
        } else {
            null
        }

        val sortOrder =
            "${MediaStore.Images.Media.DATE_TAKEN} DESC, ${MediaStore.Images.Media.DATE_ADDED} DESC"

        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val dateTakenColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
            val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val rawDateTaken = cursor.getLong(dateTakenColumn)
                val dateTaken = if (rawDateTaken > 0L) {
                    rawDateTaken
                } else {
                    cursor.getLong(dateAddedColumn) * 1000L
                }
                val sizeBytes = cursor.getLong(sizeColumn).coerceAtLeast(0L)
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                onPhoto(
                    Photo(
                        id = id.toString(),
                        uri = contentUri.toString(),
                        dateTaken = dateTaken,
                        sizeBytes = sizeBytes
                    )
                )
            }
        }
    }
}
