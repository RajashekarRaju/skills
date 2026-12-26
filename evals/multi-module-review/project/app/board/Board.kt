package board

import catalog.Issue
import catalog.IssueFeed

internal fun byProject(feed: IssueFeed): Map<String, List<Issue>> =
    feed.pending().groupBy { it.key.substringBefore('-') }

internal fun integrationName(code: String): String = when (code) {
    "git" -> "Git"
    "ci" -> "Builds"
    else -> "Other"
}
