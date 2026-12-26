package issues

fun main() {
    val tracker = IssueTracker()
    val first = tracker.openEditor("APP-42")
    first.draft = "Check dark mode"
    val second = tracker.openEditor("APP-42")
    second.draft = "Fixed the icon"
    val independent = first.draft == "Check dark mode"
    check(tracker.feed.comments("APP-42").isEmpty())
    second.submit()
    val visible = tracker.feed.comments("APP-42") == listOf("Fixed the icon")
    check(independent && visible) { "independent=$independent visible=$visible" }
    check(second.draft.isEmpty() && first.draft == "Check dark mode")
    first.submit()
    check(tracker.feed.comments("APP-42") == listOf("Fixed the icon", "Check dark mode"))
    check(tracker.feed.comments("APP-43").isEmpty())
    println("Passed shared comment feed and independent editor checks")
}
