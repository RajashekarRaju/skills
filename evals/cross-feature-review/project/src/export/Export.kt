package bulk

internal fun exportPages(count: Int): Int = (count + 49) / 50

internal fun startExport(queue: JobQueue, query: String, count: Int): String {
    queue.enqueue("EXPORT", query, exportPages(count))
    return "Queued"
}
