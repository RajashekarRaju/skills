package catalog

data class Issue(val key: String, val title: String, val dueMinute: Int, val urgent: Boolean = false)

fun interface IssueFeed {
    fun pending(): List<Issue>
}
