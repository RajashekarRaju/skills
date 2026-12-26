package details

internal fun interface Descriptions {
    fun load(key: String, reply: (String) -> Unit)
}

internal class IssueDetails(private val source: Descriptions) {
    var key: String = ""
        private set
    var description: String? = null
        private set

    fun select(issueKey: String) {
        key = issueKey
        description = null
        source.load(issueKey) { text -> description = text }
    }
}
