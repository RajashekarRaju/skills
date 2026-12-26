package preferences

internal interface Preferences {
    // Each completion runs once on the same event loop unless canceled.
    fun read(complete: (Boolean) -> Unit): () -> Unit
    fun write(enabled: Boolean, complete: (Boolean) -> Unit): () -> Unit
}

internal enum class SaveStatus { Loading, Saved, Saving, Failed }

internal class Settings(private val store: Preferences) {
    var enabled: Boolean? = null
        private set
    var status = SaveStatus.Loading
        private set
    private var cancel: (() -> Unit)? = null

    init {
        val cancelRead = store.read {
            enabled = it
            status = SaveStatus.Saved
            cancel = null
        }
        if (status == SaveStatus.Loading) cancel = cancelRead
    }

    fun change(value: Boolean) {
        if (status == SaveStatus.Loading || status == SaveStatus.Saving || value == enabled) return
        enabled = value
        save(value)
    }

    fun retry() {
        if (status == SaveStatus.Failed) save(checkNotNull(enabled))
    }

    private fun save(value: Boolean) {
        status = SaveStatus.Saving
        val cancelWrite = store.write(value) { success ->
            cancel = null
            status = if (success) SaveStatus.Saved else SaveStatus.Failed
        }
        if (status == SaveStatus.Saving) cancel = cancelWrite
    }

    fun dispose() {
        cancel?.invoke()
        cancel = null
    }
}
