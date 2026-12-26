package activity

import tracker.TriageItem
import tracker.openIssues

fun activityKeys(issues: List<TriageItem>): List<String> = openIssues(issues).map { it.key }
