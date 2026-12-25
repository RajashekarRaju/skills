package bulk

internal class Preview(private val nowMillis: () -> Long = System::currentTimeMillis) {
    val startedAtMillis = nowMillis()

    fun isFresh(): Boolean = nowMillis() - startedAtMillis < 90_000L
}
