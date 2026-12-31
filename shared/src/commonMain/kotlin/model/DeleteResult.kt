package model

sealed class DeleteResult {
    object Success : DeleteResult()
    data class PartialSuccess(val failedIds: List<String>) : DeleteResult()
    object Cancelled : DeleteResult()
}
