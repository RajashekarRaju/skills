package startup

internal data class Link(val requestId: String, val issue: String)

internal sealed interface View {
    object Board : View
    data class Details(val issue: String) : View
}

internal class WorkspaceLoader(var status: WorkspaceStatus) {
    fun retry() {
        if (status == WorkspaceStatus.Offline) status = WorkspaceStatus.Starting
    }
}

internal class Window(
    private val workspace: WorkspaceLoader,
    private val receipt: (String) -> Unit,
    restored: List<View> = emptyList(),
    private val links: IssueLinks = IssueLinks(),
) {
    val stack = restored.toMutableList()

    fun render(latest: Link?): BoardState =
        links.render(workspace.status, stack, latest, receipt)

    fun retry() = workspace.retry()

    fun recreate() = Window(workspace, receipt, stack.toList(), links)
}
