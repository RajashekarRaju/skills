package bulk

internal fun interface Scheduler {
    fun accept(payload: String): Boolean
}

internal class JobQueue(private val scheduler: Scheduler) {
    fun enqueue(action: String, query: String, pages: Int): Boolean {
        val escaped = query.replace("%", "%25").replace("|", "%7C")
        return scheduler.accept("$action|$escaped|$pages")
    }
}
