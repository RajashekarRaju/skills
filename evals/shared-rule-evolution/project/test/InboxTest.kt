package tracker

val sample = listOf(
    TriageItem("APP-42", 1, 3),
    TriageItem("APP-43", 2, 2),
    TriageItem("APP-44", 2, 1),
    TriageItem("APP-45", 3, 4, closed = true),
    TriageItem("APP-46", 1, 5),
)

fun main() {
    check(inbox.inboxKeys(sample, 2) == listOf("APP-44", "APP-43"))
    check(inbox.inboxKeys(sample, 0).isEmpty())
    check(activity.activityKeys(sample) == listOf("APP-42", "APP-43", "APP-44", "APP-46"))
    println("Passed issue inbox and activity checks")
}
