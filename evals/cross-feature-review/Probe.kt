package bulk

fun main() {
    val jobs = mutableListOf<String>()
    val queue = JobQueue { payload ->
        jobs.add(payload)
        false
    }
    check(startExport(queue, "APP%|", 50) == "Queued")
    check(retryExport(queue, "APP%|", ExportState.Failed, 50, false) == "Retry")
    check(jobs == listOf("EXPORT|APP%25%7C|1", "RETRY|APP%25%7C|1"))

    var wall = 1_000_000L
    val preview = Preview { wall }
    wall += 120_000L
    check(!preview.isFresh())
    wall -= 130_000L
    check(preview.isFresh() && preview.startedAtMillis == 1_000_000L)

    for (count in 1..30_000) {
        val pages = (count - 1) / 50 + 1
        check(exportPages(count) == pages)
        check(retryPages(count, cached = false) == pages)
        check(retryPages(count, cached = true) == 0)
    }
    check(fullPagesProcessed(51) == 1 && exportPages(51) == 2)
    check(canRetry(ExportState.Canceled))
    check(workerName("new") == "Other")
    println("Confirmed bulk export review scenarios and controls")
}
