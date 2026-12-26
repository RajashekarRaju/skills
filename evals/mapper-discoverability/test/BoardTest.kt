package startup

fun main() {
    for (status in WorkspaceStatus.values()) {
        val enabled = status == WorkspaceStatus.Available
        check(homePanel(status).boardEnabled == enabled)
        check(homePanel(status).savedSearchesEnabled == (enabled || status == WorkspaceStatus.Offline))
        for (issueId in listOf(null, "APP-42")) {
            val fresh = boardState(status, mounted = false, issueId)
            val restored = boardState(status, mounted = true, issueId)
            val expected = when (status) {
                WorkspaceStatus.Starting, WorkspaceStatus.Syncing -> BoardState.Connecting
                WorkspaceStatus.Offline -> BoardState.Retry
                WorkspaceStatus.Available -> BoardState.Ready(issueId)
            }
            check(fresh == expected)
            check(restored == BoardState.Ready(issueId.takeIf { enabled }))
        }
    }

    val startup = BoardOwner(WorkspaceStatus.Starting, pending = "APP-42")
    check(startup.state == BoardState.Connecting)
    startup.workspaceChanged(WorkspaceStatus.Offline)
    check(startup.state == BoardState.Retry)
    startup.receive("APP-43")
    startup.workspaceChanged(WorkspaceStatus.Syncing)
    check(startup.state == BoardState.Connecting)
    startup.workspaceChanged(WorkspaceStatus.Available)
    check(startup.state == BoardState.Ready("APP-43"))
    startup.receive("APP-44")
    startup.acknowledge("APP-43")
    check(startup.state == BoardState.Ready("APP-44"))
    startup.workspaceChanged(WorkspaceStatus.Offline)
    check(startup.state == BoardState.Ready(null))
    startup.workspaceChanged(WorkspaceStatus.Available)
    check(startup.state == BoardState.Ready("APP-44"))
    startup.acknowledge("APP-44")
    check(startup.state == BoardState.Ready(null))
    println("Passed startup mapping, independent home actions and request delivery checks")
}
