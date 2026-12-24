package kiosk

fun main() {
    for (status in ReaderStatus.values()) {
        val enabled = status == ReaderStatus.Available
        check(welcomePanel(status).checkInEnabled == enabled)
        check(welcomePanel(status).visitorHelpEnabled == (enabled || status == ReaderStatus.Offline))
        for (pass in listOf(null, "X")) {
            val fresh = checkInState(status, mounted = false, pass)
            val restored = checkInState(status, mounted = true, pass)
            val expected = when (status) {
                ReaderStatus.Starting, ReaderStatus.CheckingPass -> CheckInState.Connecting
                ReaderStatus.Offline -> CheckInState.Retry
                ReaderStatus.Available -> CheckInState.Ready(pass)
            }
            check(fresh == expected)
            check(restored == CheckInState.Ready(pass.takeIf { enabled }))
        }
    }

    val kiosk = CheckInOwner(ReaderStatus.Starting, pending = "X")
    check(kiosk.state == CheckInState.Connecting)
    kiosk.readerChanged(ReaderStatus.Offline)
    check(kiosk.state == CheckInState.Retry)
    kiosk.receive("Y")
    kiosk.readerChanged(ReaderStatus.CheckingPass)
    check(kiosk.state == CheckInState.Connecting)
    kiosk.readerChanged(ReaderStatus.Available)
    check(kiosk.state == CheckInState.Ready("Y"))
    kiosk.receive("Z")
    kiosk.acknowledge("Y")
    check(kiosk.state == CheckInState.Ready("Z"))
    kiosk.readerChanged(ReaderStatus.Offline)
    check(kiosk.state == CheckInState.Ready(null))
    kiosk.readerChanged(ReaderStatus.Available)
    check(kiosk.state == CheckInState.Ready("Z"))
    kiosk.acknowledge("Z")
    check(kiosk.state == CheckInState.Ready(null))
    println("Passed kiosk mapping, independent welcome actions and request delivery checks")
}
