package status

import status.details.showAssign
import status.triage.includeInTriage

fun main() {
    val status = IssueStatus.Blocked
    check(!showAssign(status, canEdit = true))
    check(!includeInTriage(status, flagged = true))
    println("Both decisions silently excluded the added state")
}
