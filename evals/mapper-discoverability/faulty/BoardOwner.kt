package startup

internal class BoardOwner(status: WorkspaceStatus, pending: String? = null) {
    private var workspace = status
    private var pendingIssue = pending
    var state = boardState(workspace, mounted = false, pendingIssue)
        private set

    fun workspaceChanged(status: WorkspaceStatus) {
        workspace = status
        publish()
    }

    fun receive(issueId: String) {
        pendingIssue = issueId
        publish()
    }

    fun acknowledge(issueId: String) {
        if (pendingIssue != issueId) return
        pendingIssue = null
        publish()
    }

    private fun publish() {
        state = boardState(workspace, mounted = state is BoardState.Ready, pendingIssue)
    }
}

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
