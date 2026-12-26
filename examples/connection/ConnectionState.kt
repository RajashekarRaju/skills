package connection

internal data class ConnectionState(
    val title: Key,
    val body: Key,
    val workspaceArg: String? = null,
    val canRetry: Boolean = false,
)
