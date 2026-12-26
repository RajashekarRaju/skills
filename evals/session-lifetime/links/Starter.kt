package startup

internal class IssueLinks {
    fun render(
        status: WorkspaceStatus,
        stack: MutableList<View>,
        latest: Link?,
        receipt: (String) -> Unit,
    ): BoardState {
        val state = boardState(status, stack.isNotEmpty(), null)
        if (state is BoardState.Ready && stack.isEmpty()) stack.add(View.Board)
        return state
    }
}
