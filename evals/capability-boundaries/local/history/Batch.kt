package history

fun BuildHistory.batch(count: Int): List<Int>? {
    require(count > 0)
    if (!cursor.acquire()) return null
    try {
        return List(count) { cursor.read() ?: return null }
    } finally {
        cursor.release()
    }
}
