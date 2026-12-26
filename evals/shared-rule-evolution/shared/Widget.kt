package widget

import tracker.TriageItem
import tracker.triageOrder

fun widgetKeys(issues: List<TriageItem>, muted: Set<String>) =
    triageOrder(issues).filterNot { it.key in muted }.take(3).map { it.key }
