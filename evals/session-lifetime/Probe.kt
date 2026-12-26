package preferences

private class DelayedStore(private val delayRead: Boolean = false) : Preferences {
    var saved = true
        private set
    private var pending: (() -> Unit)? = null
    var writes = 0
    var cancellations = 0
    var accept = true

    override fun read(complete: (Boolean) -> Unit): () -> Unit {
        if (!delayRead) {
            complete(saved)
            return {}
        }
        val finish = { complete(saved) }
        pending = finish
        return { if (pending === finish) pending = null }
    }

    override fun write(enabled: Boolean, complete: (Boolean) -> Unit): () -> Unit {
        writes++
        check(pending == null) { "Overlapping writes" }
        val finish = {
            if (accept) saved = enabled
            complete(accept)
        }
        pending = finish
        return {
            if (pending === finish) {
                cancellations++
                pending = null
            }
        }
    }

    fun finish() {
        val callback = checkNotNull(pending)
        pending = null
        callback()
    }
}

private fun reopen(first: (SettingsSession) -> Visit, second: (SettingsSession) -> Visit) {
    val store = DelayedStore()
    val workspace = SettingsSession(store)
    val visit = first(workspace)
    visit.settings.change(false)
    visit.close()
    val next = second(workspace)
    check(store.cancellations == 0 && next.settings.status == SaveStatus.Saving &&
        next.settings.enabled == false && store.saved) { "Lost pending choice on return" }
    next.settings.change(false)
    check(store.writes == 1)
    store.finish()
    check(!store.saved && next.settings.enabled == false && next.settings.status == SaveStatus.Saved)
    next.close()
    workspace.signOut()
    check(SettingsSession(store).openSettings().settings.enabled == false && store.writes == 1)
}

fun main() {
    val loading = DelayedStore(delayRead = true)
    val disabled = SettingsSession(loading).openShortcut().settings
    check(disabled.status == SaveStatus.Loading && disabled.enabled == null)
    disabled.change(false)
    check(loading.writes == 0)
    loading.finish()
    check(disabled.enabled == true && disabled.status == SaveStatus.Saved)
    for (first in listOf(SettingsSession::openSettings, SettingsSession::openShortcut)) {
        reopen(first, SettingsSession::openSettings)
        reopen(first, SettingsSession::openShortcut)
    }
    val store = DelayedStore()
    val workspace = SettingsSession(store)
    val settings = workspace.openSettings().settings
    store.accept = false
    settings.change(false)
    store.finish()
    check(settings.status == SaveStatus.Failed && settings.enabled == false && store.saved)
    store.accept = true
    settings.retry()
    store.finish()
    check(store.writes == 2 && !store.saved && settings.status == SaveStatus.Saved)
    settings.change(true)
    val other = SettingsSession(DelayedStore())
    check(other.openSettings().settings.status == SaveStatus.Saved)
    other.signOut()
    check(store.cancellations == 0)
    workspace.signOut()
    check(store.cancellations == 1 && !store.saved)
    println("Passed settings routes, delayed save, failure, retry and sign-out")
}
