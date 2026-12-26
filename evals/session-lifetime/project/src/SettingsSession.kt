package preferences

internal class Visit(val settings: Settings, val close: () -> Unit)

internal class SettingsSession(private val store: Preferences) {
    private val settings = Settings(store)

    fun openSettings(): Visit = Visit(settings) {}

    fun openShortcut(): Visit = Visit(settings) {}

    fun signOut() = settings.dispose()
}
