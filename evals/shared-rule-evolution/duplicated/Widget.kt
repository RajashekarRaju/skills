package widget

import tracker.TriageItem
import tracker.openIssues

fun widgetKeys(issues: List<TriageItem>, muted: Set<String>): List<String> =
    openIssues(issues)
        .filterNot { it.key in muted }
        .sortedWith(compareBy<TriageItem> { -it.priority }.thenBy { it.created })
        .take(3)
        .map { it.key }
