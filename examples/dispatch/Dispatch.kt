package dispatch

internal enum class DispatchStatus {
    Queued,
    Preparing,
    Sent,
}

internal fun dispatchLabel(status: DispatchStatus?, officeClosed: Boolean): String {
    if (officeClosed) return "Office closed"
    return when (status) {
        DispatchStatus.Queued, DispatchStatus.Preparing -> "Waiting"
        DispatchStatus.Sent -> "Sent"
        null -> "Unknown"
    }
}

internal fun carrierLabel(code: String): String = when (code) {
    "collected" -> "Collected"
    "delivered" -> "Delivered"
    else -> "Carrier update unavailable"
}
