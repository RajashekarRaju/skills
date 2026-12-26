package history

class BuildHistory internal constructor(
    val projectKey: String,
    internal val cursor: Cursor,
)

internal interface Cursor {
    fun acquire(): Boolean
    fun read(): Int?
    fun release()
}
