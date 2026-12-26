package updates

import catalog.Issue
import catalog.IssueFeed

class PriorityFeed(private val ranked: List<Issue>) : IssueFeed {
    override fun pending() = ranked
}

fun reminderMinute(issue: Issue) = issue.dueMinute - if (issue.urgent) 30 else 15
