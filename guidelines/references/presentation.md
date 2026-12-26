# Worked example · One decision, two action destinations

These excerpts come from the synthetic Kotlin fixture in `examples/connection` in the full
checkout. They omit imports and support types. The names, priorities and permission rules
belong to this example. It uses a synchronous store and a simulated UI.

## Which message and action go together?

A snapshot can report several flags at once. With both unsupported and failed set, the first
branch selects both resources and leaves Retry disabled even if the store permits retries.
Only two bodies need the workspace name. An unknown permission cannot enable Retry.

`ConnectionState.kt`

```kotlin
internal data class ConnectionState(
    val title: Key,
    val body: Key,
    val workspaceArg: String? = null,
    val canRetry: Boolean = false,
)
```

`ConnectionStateMapper.kt`

```kotlin
internal fun Snapshot.toConnectionState(): ConnectionState = when {
    unsupported -> ConnectionState(Unavailable, UnsupportedReason)
    failed -> ConnectionState(Failed, FailureReason, canRetry = retryAllowed == true)
    waiting -> ConnectionState(Waiting, WaitingHint)
    reconnecting -> ConnectionState(Reconnecting, ReconnectingTo, workspace)
    else -> ConnectionState(Connecting, ConnectingTo, workspace)
}
```

## Who receives the tap?

The route reads once. The store receives Retry and the host receives Back. The screen's
resolver uses the current locale for the selected keys each time it renders.

Here Back always leaves the screen. The route can forward that intent directly to the host.
If a subpage can consume Back, derive the interception decision alongside its visibility.
The route can then ask the feature to dismiss the subpage or ask the host to leave. A second
copy of the page in the navigation shell would give that decision two writers.

`ConnectionEvent.kt`

```kotlin
internal sealed interface ConnectionEvent {
    object Retry : ConnectionEvent
    object Back : ConnectionEvent
}
```

`ConnectionRoute.kt`

```kotlin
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
```

`ConnectionScreen.kt`

```kotlin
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
```

## What would catch a regression?

The mapper test exercises all 16 flag combinations with allowed, denied and unknown permission.
Changing the workspace name should affect only the two formatted bodies.

`test/ConnectionStateMapperTest.kt`

```kotlin
fun main() {
    forEachCase { input, title, body, arg, enabled ->
        val expected = ConnectionState(title, body, arg, enabled)
        val actual = input.toConnectionState()
        check(actual == expected) { "$input mapped to $actual instead of $expected" }
        val renamed = input.copy(workspace = "Backend")
        check(renamed.toConnectionState() == expected.copy(workspaceArg = arg?.let { renamed.workspace })) {
            renamed
        }
    }
    println("Passed 48 pure mapping cases")
}
```

The route test changes the resolver and checks the rendered text and callback counts.
Here `render` also checks that rendering by itself dispatches nothing.

`test/ConnectionRouteTest.kt`

```kotlin
        render("en")
        val panel = render("fr")
        panel.tapRetry()
        val expectedRetries = if (enabled) 1 else 0
        check(retries == expectedRetries && backs == 0) { input }
        panel.onBack()
        check(retries == expectedRetries && backs == 1) { input }
```
