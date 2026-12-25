package catalog

class Deadlines(private val issues: List<Issue>) : IssueFeed {
    override fun pending() = issues.sortedBy { it.dueMinute }
}
