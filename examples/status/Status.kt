package status

internal enum class IssueStatus {
    Open,
    InProgress,
    Closed,
}

internal fun statusLabel(status: IssueStatus?, archived: Boolean): String {
    if (archived) return "Archived"
    return when (status) {
        IssueStatus.Open, IssueStatus.InProgress -> "Active"
        IssueStatus.Closed -> "Closed"
        null -> "Unknown"
    }
}

internal fun sourceLabel(code: String): String = when (code) {
    "web" -> "Web"
    "api" -> "API"
    else -> "Other"
}
