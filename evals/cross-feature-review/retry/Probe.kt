package bulk

fun main() {
    for (accept in listOf(false, true)) {
        val calls = mutableListOf<String>()
        val queue = JobQueue { payload ->
            calls.add(payload)
            accept
        }
        val result = RetryPanel(queue, "APP-42", 51).tapRetry()
        check(result == if (accept) "Export queued" else "Try again")
        check(calls == listOf("RETRY|APP-42|2")) { "One tap sent ${calls.size} requests" }
    }
}
