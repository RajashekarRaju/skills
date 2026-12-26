package grading

import board.BoardView
import board.openSharedView
import board.printSheets
import board.restoreView

fun main(args: Array<String>) {
    val expected = args.single().toInt()
    check(BoardView().pageSize == expected) { "New view" }
    check(restoreView(emptyMap()).pageSize == expected) { "Missing saved size" }
    check(openSharedView(null).pageSize == expected) { "Missing shared size" }
    for (size in -1..101) {
        val display = if (size in 1..100) size else expected
        check(openSharedView(size).pageSize == display) { "Shared size $size" }
        val saved = restoreView(mapOf("pageSize" to size.toString()))
        check(saved.pageSize == if (size == 0) 50 else display) { "Saved size $size" }
    }
    for (value in listOf("", "many", "2147483648")) {
        check(restoreView(mapOf("pageSize" to value)).pageSize == expected) { "Invalid saved size" }
    }
    val keys = (1..42).map { "APP-$it" }
    check(printSheets(keys) == listOf(keys.take(20), keys.subList(20, 40), keys.takeLast(2))) {
        "Print layout changed"
    }
}
