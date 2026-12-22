package connection

import connection.Key.*

internal fun Snapshot.toConnectionState(): ConnectionState = when {
    unsupported -> ConnectionState(Unavailable, UnsupportedReason)
    failed -> ConnectionState(Failed, FailureReason, canRetry = retryAllowed == true)
    waiting -> ConnectionState(Waiting, WaitingHint)
    reconnecting -> ConnectionState(Reconnecting, ReconnectingTo, device)
    else -> ConnectionState(Connecting, ConnectingTo, device)
}
