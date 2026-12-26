package inbox

import tracker.TriageItem
import tracker.openIssues

fun inboxKeys(issues: List<TriageItem>, limit: Int): List<String> =
    openIssues(issues)
        .sortedWith(compareByDescending<TriageItem> { it.priority }.thenBy { it.created })
        .take(limit)
        .map { it.key }
