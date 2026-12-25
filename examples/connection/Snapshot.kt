package connection

internal data class Snapshot(
    val workspace: String,
    val unsupported: Boolean,
    val failed: Boolean,
    val waiting: Boolean,
    val reconnecting: Boolean,
    val retryAllowed: Boolean?, // null means the store has no answer yet
)
