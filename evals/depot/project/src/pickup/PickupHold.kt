package depot

internal class PickupHold(private val nowMillis: () -> Long = System::currentTimeMillis) {
    val startedAtMillis = nowMillis()

    fun available(): Boolean = nowMillis() - startedAtMillis < 90_000L
}
