package connection

import connection.ConnectionStore.Event
import connection.Key.*

internal object ConnectionScreen {
    fun render(input: Snapshot, resolve: Resolve, onEvent: (Event) -> Unit): Panel {
        val title = when {
            input.unsupported -> Unavailable
            input.failed -> Failed
            input.waiting -> Waiting
            input.reconnecting -> Reconnecting
            else -> Connecting
        }
        val body = when {
            input.unsupported -> resolve(UnsupportedReason, null)
            input.failed -> resolve(FailureReason, null)
            input.waiting -> resolve(WaitingHint, null)
            input.reconnecting -> resolve(ReconnectingTo, input.workspace)
            else -> resolve(ConnectingTo, input.workspace)
        }
        return Panel(
            title = resolve(title, null),
            body = body,
            retryEnabled = !input.unsupported && input.failed && input.retryAllowed == true,
            onRetry = { onEvent(Event.Retry) },
            onBack = { onEvent(Event.Back) },
        )
    }
}

internal fun connectionRoute(store: ConnectionStore, resolve: Resolve, back: () -> Unit): Panel =
    ConnectionScreen.render(store.current, resolve) { event ->
        when (event) {
            Event.Back -> back()
            Event.Retry -> store.retry()
        }
    }
