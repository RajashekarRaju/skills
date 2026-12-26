package startup

fun main() {
    val workspace = WorkspaceLoader(WorkspaceStatus.Available)
    val home = Window(workspace, {})
    home.render(null)
    check(home.stack == listOf(View.Board))
    val prior = View.Details("APP-40")
    val restored = Window(workspace, {}, listOf(prior))
    restored.render(null)
    check(restored.stack == listOf(prior))

    val receipts = mutableListOf<String>()
    val first = Window(workspace, { receipts.add(it) })
    val secondReceipts = mutableListOf<String>()
    val second = Window(workspace, { secondReceipts.add(it) })
    val a = Link("a", "APP-41")
    val b = Link("b", "APP-42")
    workspace.status = WorkspaceStatus.Offline
    check(first.render(a) == BoardState.Retry)
    first.retry()
    check(first.render(b) == BoardState.Connecting)
    check(first.stack.isEmpty() && receipts.isEmpty())
    workspace.status = WorkspaceStatus.Available
    first.render(b)
    second.render(b)
    first.render(b.copy())
    second.render(b.copy())
    val destination = View.Details(b.issue)
    check(first.stack == listOf(destination) && receipts == listOf("b"))
    check(second.stack == first.stack && secondReceipts == receipts)

    // The previous receipt is still in flight when a new request arrives.
    val next = b.copy(requestId = "c")
    first.render(next)
    check(first.stack == listOf(destination, destination) && receipts == listOf("b", "c"))
    first.stack.add(prior)
    workspace.status = WorkspaceStatus.Syncing
    first.render(null)
    workspace.status = WorkspaceStatus.Available
    first.render(null)
    check(first.stack.last() == prior)
    val recreated = first.recreate()
    recreated.render(next.copy())
    check(recreated.stack == first.stack && receipts == listOf("b", "c")) {
        "Replayed after recreation: ${recreated.stack}, receipts=$receipts"
    }
    println("Passed link replacement, isolated windows and redelivery")
}
