package inbox

import tracker.TriageItem
import tracker.triageOrder

fun inboxKeys(issues: List<TriageItem>, limit: Int) = triageOrder(issues).take(limit).map { it.key }
