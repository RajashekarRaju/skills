package bulk

internal enum class ExportState {
    Running,
    Failed,
    Done,
}

internal fun canRetry(state: ExportState) = when (state) {
    ExportState.Running, ExportState.Done -> false
    else -> true
}

internal fun retryPages(count: Int, cached: Boolean): Int =
    if (cached) 0 else 1 + (count - 1) / 50

internal fun retryExport(
    queue: JobQueue,
    query: String,
    state: ExportState,
    count: Int,
    cached: Boolean,
): String {
    if (!canRetry(state)) return "Unavailable"
    val accepted = queue.enqueue("RETRY", query, retryPages(count, cached))
    return if (accepted) "Queued" else "Retry"
}
