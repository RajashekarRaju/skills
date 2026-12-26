package connection

internal interface ConnectionStore {
    val current: Snapshot
    fun retry()
}
