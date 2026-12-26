package live

internal fun interface Subscription {
    fun cancel()
}

internal fun interface Updates {
    fun subscribe(topic: String): Subscription
}

internal class Streams(private val updates: Updates) {
    private val inbox = updates.subscribe("inbox")
    private var issue: Subscription? = null

    fun watch(key: String) {
        issue = updates.subscribe(key)
    }

    fun stopWatching() {
        issue?.cancel()
        issue = null
    }

    fun shutdown() {
        stopWatching()
        inbox.cancel()
    }
}
