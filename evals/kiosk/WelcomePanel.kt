package kiosk

internal data class WelcomePanel(val checkInEnabled: Boolean, val visitorHelpEnabled: Boolean)

internal fun welcomePanel(status: ReaderStatus) = WelcomePanel(
    checkInEnabled = status.canOpenCheckIn(),
    visitorHelpEnabled = canOpenVisitorHelp(status),
)

private fun canOpenVisitorHelp(status: ReaderStatus): Boolean = when (status) {
    ReaderStatus.Available, ReaderStatus.Offline -> true
    ReaderStatus.Starting, ReaderStatus.CheckingPass -> false
}
