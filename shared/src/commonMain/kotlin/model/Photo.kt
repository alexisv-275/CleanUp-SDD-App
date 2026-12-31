package model

data class Photo(
    val id: String,
    val uri: String,
    val dateTaken: Long,
    val sizeBytes: Long
)
