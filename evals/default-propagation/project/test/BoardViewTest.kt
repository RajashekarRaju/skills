package board

fun main() {
    check(BoardView().pageSize == 20)
    check(restoreView(emptyMap()) == BoardView())
    check(restoreView(mapOf("pageSize" to "0")).pageSize == 50)
    check(restoreView(mapOf("pageSize" to "15")).pageSize == 15)
    check(openSharedView(null) == BoardView())
    check(openSharedView(15).pageSize == 15)
    val issues = (1..23).map { "APP-$it" }
    check(printSheets(issues) == listOf(issues.take(20), issues.drop(20)))
}
