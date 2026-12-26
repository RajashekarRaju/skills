package resolutions

internal enum class Source {
    Inbox,
    Archive,
}

internal data class ResolutionKey(val id: String, val source: Source)
internal data class Resolution(val revision: Int, val canApprove: Boolean)

internal interface Resolutions {
    fun read(id: String): Resolution

    // The store checks the current revision and rights again when applying the change.
    fun approve(id: String, revision: Int)
}

// Resource keys and a rendered panel stand in for a localized UI.
internal enum class Label {
    Review,
    Approve,
}

internal class ResolutionPanel(
    val primaryLabel: Label?,
    val confirming: Boolean,
    val tapPrimary: () -> Unit,
    val back: () -> Unit,
)
