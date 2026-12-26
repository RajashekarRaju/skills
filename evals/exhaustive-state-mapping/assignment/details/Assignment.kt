package status.details

import status.IssueStatus

private fun IssueStatus.canAssign() = when (this) {
    IssueStatus.Open, IssueStatus.InProgress -> true
    else -> false
}

internal fun showAssign(status: IssueStatus, canEdit: Boolean): Boolean =
    canEdit && status.canAssign()
