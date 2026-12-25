package connection

internal fun connectionScreen(
    state: ConnectionState,
    resolve: Resolve,
    onEvent: (ConnectionEvent) -> Unit,
) = Panel(
    title = resolve(state.title, null),
    body = resolve(state.body, state.workspaceArg),
    retryEnabled = state.canRetry,
    onRetry = { onEvent(ConnectionEvent.Retry) },
    onBack = { onEvent(ConnectionEvent.Back) },
)
