package issues

internal class IssueTracker {
    private val store = CommentStore()
    val feed: CommentFeed = store

    fun openEditor(issueId: String) = CommentEditor(issueId, store)
}
