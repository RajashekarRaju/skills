package startup

internal data class HomePanel(val boardEnabled: Boolean, val savedSearchesEnabled: Boolean)

internal fun homePanel(status: WorkspaceStatus) = HomePanel(
    boardEnabled = status.canOpenBoard(),
    savedSearchesEnabled = canOpenSavedSearches(status),
)

private fun canOpenSavedSearches(status: WorkspaceStatus): Boolean = when (status) {
    WorkspaceStatus.Available, WorkspaceStatus.Offline -> true
    WorkspaceStatus.Starting, WorkspaceStatus.Syncing -> false
}
