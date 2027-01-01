package data

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import model.MonthGroup
import model.Photo
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSNumber
import platform.Foundation.NSSortDescriptor
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.valueForKey
import platform.Photos.PHAsset
import platform.Photos.PHAssetMediaTypeImage
import platform.Photos.PHAssetResource
import platform.Photos.PHFetchOptions
import platform.Photos.PHFetchResult

@OptIn(ExperimentalForeignApi::class)
class GalleryRepositoryIos : GalleryRepository {

    override suspend fun getMonthGroups(): List<MonthGroup> = withContext(Dispatchers.Default) {
        val fetchResult = fetchImageAssets()
        val calendar = NSCalendar.currentCalendar
        val grouped = LinkedHashMap<YearMonthKey, MutableList<Photo>>()

        val count = fetchResult.count.toInt()
        for (index in 0 until count) {
            val asset = fetchResult.objectAtIndex(index.toULong()) as? PHAsset ?: continue
            val (year, month) = extractYearMonth(asset, calendar)
            val photo = asset.toPhoto()
            val key = YearMonthKey(year = year, month = month)
            grouped.getOrPut(key) { mutableListOf() }.add(photo)
        }

        grouped.entries
            .sortedWith(
                compareByDescending<Map.Entry<YearMonthKey, MutableList<Photo>>> { it.key.year }
                    .thenByDescending { it.key.month }
            )
            .map { (key, photos) ->
                MonthGroup(
                    month = key.month,
                    year = key.year,
                    photos = photos.sortedByDescending { it.dateTaken },
                    reviewedCount = 0
                )
            }
    }

    override suspend fun getPhotosForMonth(month: Int, year: Int): List<Photo> =
        withContext(Dispatchers.Default) {
            val fetchResult = fetchImageAssets()
            val calendar = NSCalendar.currentCalendar
            val photos = mutableListOf<Photo>()

            val count = fetchResult.count.toInt()
            for (index in 0 until count) {
                val asset = fetchResult.objectAtIndex(index.toULong()) as? PHAsset ?: continue
                val (assetYear, assetMonth) = extractYearMonth(asset, calendar)
                if (assetYear == year && assetMonth == month) {
                    photos.add(asset.toPhoto())
                }
            }

            photos.sortedByDescending { it.dateTaken }
        }

    private fun fetchImageAssets(): PHFetchResult {
        val options = PHFetchOptions().apply {
            sortDescriptors = listOf(
                NSSortDescriptor(key = "creationDate", ascending = false)
            )
        }
        return PHAsset.fetchAssetsWithMediaType(PHAssetMediaTypeImage, options)
    }

    private fun extractYearMonth(asset: PHAsset, calendar: NSCalendar): Pair<Int, Int> {
        val creationDate = asset.creationDate ?: return 1970 to 1
        val components = calendar.components(
            NSCalendarUnitYear or NSCalendarUnitMonth,
            fromDate = creationDate
        )
        return components.year.toInt() to components.month.toInt()
    }

    private fun PHAsset.toPhoto(): Photo {
        val identifier = localIdentifier
        val dateTakenMillis = ((creationDate?.timeIntervalSince1970 ?: 0.0) * 1000.0).toLong()
        return Photo(
            id = identifier,
            uri = "ph://$identifier",
            dateTaken = dateTakenMillis,
            sizeBytes = extractSizeBytes(this)
        )
    }

    private fun extractSizeBytes(asset: PHAsset): Long {
        val resources = PHAssetResource.assetResourcesForAsset(asset)
        val firstResource = resources.firstOrNull() as? PHAssetResource ?: return 0L
        val rawSize = firstResource.valueForKey("fileSize")
        return when (rawSize) {
            is NSNumber -> rawSize.longLongValue
            is Number -> rawSize.toLong()
            else -> 0L
        }
    }

    private data class YearMonthKey(val year: Int, val month: Int)
}
