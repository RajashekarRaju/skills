package status.triage

import status.IssueStatus

internal fun includeInTriage(state: IssueStatus, flagged: Boolean): Boolean =
    flagged && (state == IssueStatus.Open || state == IssueStatus.InProgress)
