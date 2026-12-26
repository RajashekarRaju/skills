package status

fun main() {
    val labels = mapOf(
        IssueStatus.Open to "Active",
        IssueStatus.InProgress to "Active",
        IssueStatus.Closed to "Closed",
        null to "Unknown",
    )
    for ((status, label) in labels) {
        check(statusLabel(status, archived = false) == label)
        check(statusLabel(status, archived = true) == "Archived")
    }

    check(sourceLabel("web") == "Web")
    check(sourceLabel("api") == "API")
    check(sourceLabel("new-source-code") == "Other")
    println("Passed closed status outcomes, archive precedence and unknown source fallback")
}
