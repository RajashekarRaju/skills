package kiosk

internal class CheckInOwner(status: ReaderStatus, pending: String? = null) {
    private var reader = status
    private var pendingPass = pending
    var state = checkInState(reader, mounted = false, pendingPass)
        private set

    fun readerChanged(status: ReaderStatus) {
        reader = status
        publish()
    }

    fun receive(pass: String) {
        pendingPass = pass
        publish()
    }

    fun acknowledge(pass: String) {
        if (pendingPass != pass) return
        pendingPass = null
        publish()
    }

    private fun publish() {
        state = checkInState(reader, mounted = state is CheckInState.Ready, pendingPass)
    }
}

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
