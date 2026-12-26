package preferences

fun main() {
    var saved = true
    val store = object : Preferences {
        override fun read(complete: (Boolean) -> Unit): () -> Unit {
            complete(saved)
            return {}
        }
        override fun write(enabled: Boolean, complete: (Boolean) -> Unit): () -> Unit {
            saved = enabled
            complete(true)
            return {}
        }
    }
    val workspace = SettingsSession(store)
    val visit = workspace.openSettings()
    check(visit.settings.enabled == true)
    visit.settings.change(false)
    check(visit.settings.status == SaveStatus.Saved && !saved)
    visit.close()
    workspace.signOut()
    check(SettingsSession(store).openShortcut().settings.enabled == false)
    println("Passed notification preference checks")
}
