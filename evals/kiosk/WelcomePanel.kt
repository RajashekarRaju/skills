package kiosk

internal data class WelcomePanel(val checkInEnabled: Boolean)

internal fun welcomePanel(status: ReaderStatus) = WelcomePanel(status.canOpenCheckIn())
