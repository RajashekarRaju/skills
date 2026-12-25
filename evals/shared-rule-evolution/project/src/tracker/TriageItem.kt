package tracker

data class TriageItem(val key: String, val priority: Int, val created: Int, val closed: Boolean = false)

internal fun openIssues(issues: List<TriageItem>) = issues.filterNot { it.closed }
