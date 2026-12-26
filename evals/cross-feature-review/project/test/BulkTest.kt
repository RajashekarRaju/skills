package bulk

fun main() {
    val jobs = mutableListOf<String>()
    val queue = JobQueue { jobs.add(it) }
    check(startExport(queue, "APP|open", 51) == "Queued")
    check(retryExport(queue, "APP", ExportState.Failed, 75, false) == "Queued")
    check(retryExport(queue, "API", ExportState.Failed, 75, true) == "Queued")
    check(retryExport(queue, "APP", ExportState.Running, 10, false) == "Unavailable")
    check(jobs == listOf("EXPORT|APP%7Copen|2", "RETRY|APP|2", "RETRY|API|0"))
    check(fullPagesProcessed(75) == 1)
    check(workerName("unknown") == "Other")

    var now = 10_000L
    val preview = Preview { now }
    now += 89_999L
    check(preview.isFresh())
    now++
    check(!preview.isFresh() && preview.startedAtMillis == 10_000L)
    println("Passed bulk issue export checks")
}
