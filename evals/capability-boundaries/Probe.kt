package grading

import history.FakeHistory
import history.BuildHistory
import coverage.projectLabel
import coverage.coverageBadge

fun verifyFailures(read: (BuildHistory) -> String, missing: String, count: Int) {
    val refused = FakeHistory(false, emptyList())
    check(read(refused.history) == missing)
    check(refused.calls == listOf("open"))
    for (n in 0 until count) {
        val absent = FakeHistory(true, List(n) { 80 } + listOf(null))
        check(read(absent.history) == missing)
        check(absent.calls == listOf("open") + List(n + 1) { "read" } + "close")
    }
}

fun verify(read: (BuildHistory) -> String, missing: String, expected: (Int) -> String) {
    verifyFailures(read, missing, 3)
    for ((values, median) in listOf(
        listOf(0, 100, 0) to 0,
        listOf(100, 1, 79) to 79,
        listOf(80, 0, 89) to 80,
        listOf(100, 75, 100) to 100,
    )) {
        val fake = FakeHistory(true, values)
        check(read(fake.history) == expected(median))
        check(fake.calls == listOf("open", "read", "read", "read", "close"))
    }
}

fun main() {
    val fake = FakeHistory(true, emptyList())
    check(projectLabel(fake.history) == "Project APP" && fake.calls.isEmpty())
    verify(::coverageBadge, "Unavailable") { if (it < 80) "Low" else "Healthy" }
}
