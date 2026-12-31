package data

import model.MonthGroup
import model.Photo

interface GalleryRepository {
    suspend fun getMonthGroups(): List<MonthGroup>
    suspend fun getPhotosForMonth(month: Int, year: Int): List<Photo>
}
