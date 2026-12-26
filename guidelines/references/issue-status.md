# Worked example · Issue status

A project can be archived regardless of issue status. Handle that override first, then map the
nullable status explicitly. If the app adds an issue status, the compiler requires a branch.
Issue source codes arrive as strings and can grow independently, so unfamiliar codes use the defined
fallback. Use the project's resource mechanism for real display text.

`Status.kt`

```kotlin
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
```

Exercise both archive states for every issue status, including absent status. Check known and
unfamiliar source codes. To verify the compiler guarantee, temporarily add an issue status and
compile the production mapper before handling that status.
