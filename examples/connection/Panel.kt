package connection

// Stand-ins for string resources, the current locale's resolver and rendered controls.
internal enum class Key {
    Unavailable, UnsupportedReason,
    Failed, FailureReason,
    Waiting, WaitingHint,
    Reconnecting, ReconnectingTo,
    Connecting, ConnectingTo,
}

internal typealias Resolve = (Key, String?) -> String

internal class Panel(
    val title: String,
    val body: String,
    val retryEnabled: Boolean,
    private val onRetry: () -> Unit,
    val onBack: () -> Unit,
) {
    fun tapRetry() {
        if (retryEnabled) onRetry()
    }
}
