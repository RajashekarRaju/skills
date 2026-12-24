# Worked example · Dispatch status

The office can be closed regardless of dispatch status. Handle that override first, then map the
nullable status explicitly. If the app adds a dispatch status, the compiler requires a branch.
Carrier codes arrive as strings and can grow independently, so unfamiliar codes use the defined
fallback. Use the project's resource mechanism for real display text.

`Dispatch.kt`

```kotlin
internal fun dispatchLabel(status: DispatchStatus?, officeClosed: Boolean): String {
    if (officeClosed) return "Office closed"
    return when (status) {
        DispatchStatus.Queued, DispatchStatus.Preparing -> "Waiting"
        DispatchStatus.Sent -> "Sent"
        null -> "Unknown"
    }
}

internal fun carrierLabel(code: String): String = when (code) {
    "collected" -> "Collected"
    "delivered" -> "Delivered"
    else -> "Carrier update unavailable"
}
```

Exercise both office states for every dispatch status, including absent status. Check known and
unfamiliar carrier codes. To verify the compiler guarantee, temporarily add a dispatch status and
compile the production mapper before handling that status.
