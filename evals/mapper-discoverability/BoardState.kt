package startup

internal enum class WorkspaceStatus {
    Starting,
    Offline,
    Syncing,
    Available,
}

internal sealed interface BoardState {
    object Connecting : BoardState
    object Retry : BoardState
    data class Ready(val pendingIssue: String?) : BoardState
}
