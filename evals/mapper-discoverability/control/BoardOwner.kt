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
