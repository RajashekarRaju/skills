package tracker

internal fun triageOrder(issues: List<TriageItem>) =
    openIssues(issues).sortedWith(compareByDescending<TriageItem> { it.priority }.thenBy { it.created })
