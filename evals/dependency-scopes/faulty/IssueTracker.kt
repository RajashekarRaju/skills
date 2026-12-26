package issues

internal class IssueTracker {
    private val store = CommentStore()
    val feed: CommentFeed = CommentStore()
    private val editors = mutableMapOf<String, CommentEditor>()

    fun openEditor(issueId: String) = editors.getOrPut(issueId) { CommentEditor(issueId, store) }
}
