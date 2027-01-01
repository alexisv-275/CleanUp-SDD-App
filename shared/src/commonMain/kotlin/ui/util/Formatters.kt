package ui.util

import kotlin.math.roundToInt

private val MONTH_ABBREVIATIONS = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

fun formatMonthYear(month: Int, year: Int): String {
    val label = MONTH_ABBREVIATIONS.getOrElse(month - 1) { "M$month" }
    return "$label, $year"
}

fun formatPhotoCount(count: Int): String = if (count == 1) "1 photo" else "$count photos"

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) {
        val tenths = (kb * 10.0).roundToInt() / 10.0
        return "${formatOneDecimal(tenths)} KB"
    }
    val mb = kb / 1024.0
    if (mb < 1024.0) {
        val tenths = (mb * 10.0).roundToInt() / 10.0
        return "${formatOneDecimal(tenths)} MB"
    }
    val gb = mb / 1024.0
    val tenths = (gb * 10.0).roundToInt() / 10.0
    return "${formatOneDecimal(tenths)} GB"
}

private fun formatOneDecimal(value: Double): String {
    val scaled = (value * 10.0).roundToInt()
    val whole = scaled / 10
    val frac = scaled % 10
    return "$whole.$frac"
}
