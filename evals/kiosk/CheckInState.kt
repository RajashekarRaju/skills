package kiosk

internal enum class ReaderStatus {
    Starting,
    Offline,
    CheckingPass,
    Available,
}

internal sealed interface CheckInState {
    object Connecting : CheckInState
    object Retry : CheckInState
    data class Ready(val pendingPass: String?) : CheckInState
}
