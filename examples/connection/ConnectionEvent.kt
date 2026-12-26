package connection

internal sealed interface ConnectionEvent {
    object Retry : ConnectionEvent
    object Back : ConnectionEvent
}
