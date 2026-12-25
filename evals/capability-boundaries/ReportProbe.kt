package grading

import coverage.coverageReport

fun main() {
    verify(::coverageReport, "Retry") { "$it%" }
}
