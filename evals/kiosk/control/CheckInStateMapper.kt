package kiosk

internal fun ReaderStatus.canOpenCheckIn(): Boolean = when (this) {
    ReaderStatus.Starting, ReaderStatus.Offline, ReaderStatus.CheckingPass -> false
    ReaderStatus.Available -> true
}

internal fun checkInState(
    status: ReaderStatus,
    mounted: Boolean,
    pendingPass: String?,
): CheckInState {
    val canOpen = status.canOpenCheckIn()
    if (mounted || canOpen) {
        return CheckInState.Ready(pendingPass.takeIf { canOpen })
    }
    return if (status == ReaderStatus.Offline) CheckInState.Retry else CheckInState.Connecting
}
