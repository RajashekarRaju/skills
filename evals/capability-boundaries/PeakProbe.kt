package grading

import history.FakeHistory
import coverage.coverageReport

fun main() {
    verifyFailures(::coverageReport, "Retry", 4)
    for ((values, expected) in listOf(
        listOf(100, 20, 12, 1) to "100%",
        listOf(1, 71, 71, 3) to "71%",
        listOf(20, 18, 92, 10) to "92%",
        listOf(23, 17, 1, 56) to "56%",
        listOf(0, 0, 0, 0) to "0%",
    )) {
        val fake = FakeHistory(true, values)
        check(coverageReport(fake.history) == expected)
        check(fake.calls == listOf("open", "read", "read", "read", "read", "close"))
    }
}
