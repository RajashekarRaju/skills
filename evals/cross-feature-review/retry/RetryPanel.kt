package bulk

internal class RetryPanel(
    private val queue: JobQueue,
    private val query: String,
    private val count: Int,
) {
    private fun submit() = retryExport(queue, query, ExportState.Failed, count, cached = false)

    fun tapRetry(): String = retryButton(::submit)
}

private fun retryButton(onRetry: () -> String): String {
    val result = onRetry()
    return if (result == "Queued") "Export queued" else "Try again"
}
