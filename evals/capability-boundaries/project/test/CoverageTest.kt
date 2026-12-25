package coverage

import history.FakeHistory

fun main() {
    val fake = FakeHistory(true, emptyList())
    check(projectLabel(fake.history) == "Project APP")
    check(fake.calls.isEmpty())
    println("Passed dashboard checks")
}
