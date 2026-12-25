package connection

import connection.Key.*

// Group every four-bit combination by the outcome it must display.
internal fun forEachCase(assertCase: (Snapshot, Key, Key, String?, Boolean) -> Unit) {
    fun cases(masks: IntRange, title: Key, body: Key, workspaceArg: String? = null) {
        for (mask in masks) {
            for (allowed in listOf(true, false, null)) {
                val input = Snapshot(
                    workspace = "Mobile",
                    unsupported = mask and 8 != 0,
                    failed = mask and 4 != 0,
                    waiting = mask and 2 != 0,
                    reconnecting = mask and 1 != 0,
                    retryAllowed = allowed,
                )
                assertCase(input, title, body, workspaceArg, title == Failed && allowed == true)
            }
        }
    }
    cases(0..0, Connecting, ConnectingTo, "Mobile")
    cases(1..1, Reconnecting, ReconnectingTo, "Mobile")
    cases(2..3, Waiting, WaitingHint)
    cases(4..7, Failed, FailureReason)
    cases(8..15, Unavailable, UnsupportedReason)
}

fun main() {
    forEachCase { input, title, body, arg, enabled ->
        var reads = 0
        var retries = 0
        var backs = 0
        val store = object : ConnectionStore {
            override val current: Snapshot get() {
                reads++
                return input
            }
            override fun retry() {
                retries++
            }
        }
        fun render(locale: String): Panel {
            val before = reads
            val panel = connectionRoute(
                store,
                resolve = { key, value -> "$locale/$key/$value" },
                back = { backs++ },
            )
            check(reads == before + 1) { input }
            check(panel.title == "$locale/$title/null" && panel.body == "$locale/$body/$arg") { input }
            check(panel.retryEnabled == enabled) { input }
            check(retries == 0 && backs == 0) { input }
            return panel
        }
        render("en")
        val panel = render("fr")
        panel.tapRetry()
        val expectedRetries = if (enabled) 1 else 0
        check(retries == expectedRetries && backs == 0) { input }
        panel.onBack()
        check(retries == expectedRetries && backs == 1) { input }
    }
    println("Passed 48 route cases with resolver changes, Retry and Back")
}
