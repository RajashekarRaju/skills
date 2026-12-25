package startup

internal fun WorkspaceStatus.canOpenBoard(): Boolean = when (this) {
    WorkspaceStatus.Starting, WorkspaceStatus.Offline, WorkspaceStatus.Syncing -> false
    WorkspaceStatus.Available -> true
}

internal fun boardState(
    status: WorkspaceStatus,
    mounted: Boolean,
    pendingIssue: String?,
): BoardState {
    val canOpen = status.canOpenBoard()
    if (mounted || canOpen) {
        return BoardState.Ready(pendingIssue.takeIf { canOpen })
    }
    return if (status == WorkspaceStatus.Offline) BoardState.Retry else BoardState.Connecting
}
