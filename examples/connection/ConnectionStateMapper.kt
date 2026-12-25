package connection

import connection.Key.*

internal fun Snapshot.toConnectionState(): ConnectionState = when {
    unsupported -> ConnectionState(Unavailable, UnsupportedReason)
    failed -> ConnectionState(Failed, FailureReason, canRetry = retryAllowed == true)
    waiting -> ConnectionState(Waiting, WaitingHint)
    reconnecting -> ConnectionState(Reconnecting, ReconnectingTo, workspace)
    else -> ConnectionState(Connecting, ConnectingTo, workspace)
}
