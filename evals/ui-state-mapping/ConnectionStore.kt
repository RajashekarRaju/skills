package connection

internal interface ConnectionStore {
    val current: Snapshot
    fun retry()

    sealed interface Event {
        object Retry : Event
        object Back : Event
    }
}
