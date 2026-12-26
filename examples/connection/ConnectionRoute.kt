package connection

internal fun connectionRoute(
    store: ConnectionStore,
    resolve: Resolve,
    back: () -> Unit,
): Panel =
    connectionScreen(store.current.toConnectionState(), resolve) { event ->
        when (event) {
            ConnectionEvent.Back -> back()
            ConnectionEvent.Retry -> store.retry()
        }
    }
