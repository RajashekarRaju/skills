package board

data class BoardView(val pageSize: Int = 20)

internal fun viewForPageSize(size: Int?): BoardView =
    if (size != null && size in 1..100) BoardView(size) else BoardView()

fun openSharedView(size: Int?): BoardView = viewForPageSize(size)
