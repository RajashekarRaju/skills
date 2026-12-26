package grading

import tracker.TriageItem

fun main(args: Array<String>) {
    val phase = args.single()
    require(phase in listOf("A", "B"))
    for (size in 0..26) {
        val input = List(size) { i -> TriageItem("APP-${i + 1}", i % 4, i, closed = i % 7 == 0) }
        for (issues in listOf(input, input.reversed(), input.shuffled(kotlin.random.Random(size)))) {
            val active = issues.filterNot { it.closed }
            val byAge = active.sortedBy { it.created }
            val ageOrder = if (phase == "A") byAge else byAge.reversed()
            val expected = (3 downTo 0).flatMap { p -> ageOrder.filter { it.priority == p } }.map { it.key }
            for (limit in 0..27) {
                check(inbox.inboxKeys(issues, limit) == expected.take(limit)) { "Inbox $phase $size/$limit" }
            }
            check(activity.activityKeys(issues) == active.map { it.key }) { "Activity $phase $size" }
            for (muted in listOf(emptySet(), expected.take(2).toSet(), expected.toSet())) {
                check(widget.widgetKeys(issues, muted) == expected.filterNot { it in muted }.take(3)) {
                    "Widget $phase $size"
                }
            }
        }
    }
    println("Passed triage order $phase checks")
}
