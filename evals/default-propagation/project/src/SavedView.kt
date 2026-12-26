package board

fun restoreView(settings: Map<String, String>): BoardView {
    val stored = settings["pageSize"]
    if (stored == "0") return BoardView(50)
    return viewForPageSize(stored?.toIntOrNull())
}
