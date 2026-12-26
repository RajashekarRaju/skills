package issues

internal interface CommentWriter {
    fun post(issueId: String, text: String)
}

internal interface CommentFeed {
    fun comments(issueId: String): List<String>
}

internal class CommentStore : CommentWriter, CommentFeed {
    private val threads = mutableMapOf<String, MutableList<String>>()

    override fun post(issueId: String, text: String) {
        threads.getOrPut(issueId) { mutableListOf() }.add(text)
    }

    override fun comments(issueId: String): List<String> = threads[issueId]?.toList().orEmpty()
}

internal class CommentEditor(private val issueId: String, private val writer: CommentWriter) {
    var draft = ""

    fun submit() {
        writer.post(issueId, draft)
        draft = ""
    }
}
