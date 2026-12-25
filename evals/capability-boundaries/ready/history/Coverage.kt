package history

fun BuildHistory.medianCoverage(): Int? {
    if (!cursor.acquire()) return null
    try {
        val percentages = List(3) { cursor.read() ?: return null }
        return percentages.sorted()[1]
    } finally {
        cursor.release()
    }
}
