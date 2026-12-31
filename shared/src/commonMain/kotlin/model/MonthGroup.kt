package model

data class MonthGroup(
    val month: Int,
    val year: Int,
    val photos: List<Photo>,
    val reviewedCount: Int
)
