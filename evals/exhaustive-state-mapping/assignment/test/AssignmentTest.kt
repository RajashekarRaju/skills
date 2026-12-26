package status

import status.details.showAssign
import status.triage.includeInTriage

fun main() {
    for (status in listOf(IssueStatus.Open, IssueStatus.InProgress)) {
        check(showAssign(status, canEdit = true))
        check(!showAssign(status, canEdit = false))
        check(includeInTriage(status, flagged = true))
        check(!includeInTriage(status, flagged = false))
    }
    check(!showAssign(IssueStatus.Closed, canEdit = true))
    check(!includeInTriage(IssueStatus.Closed, flagged = true))
    println("Passed status assignment checks")
}
