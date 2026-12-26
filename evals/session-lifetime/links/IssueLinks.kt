package startup

internal class IssueLinks {
    private val delivered = mutableSetOf<String>()

    fun render(
        status: WorkspaceStatus,
        stack: MutableList<View>,
        latest: Link?,
        receipt: (String) -> Unit,
    ): BoardState {
        val pending = latest?.takeUnless { it.requestId in delivered }
        val state = boardState(status, stack.isNotEmpty(), pending?.issue)
        if (state is BoardState.Ready && state.pendingIssue != null && pending != null) {
            stack.add(View.Details(state.pendingIssue))
            delivered.add(pending.requestId)
            receipt(pending.requestId)
        } else if (state is BoardState.Ready && stack.isEmpty()) {
            stack.add(View.Board)
        }
        return state
    }
}
