package proofs

internal enum class Source {
    Inbox,
    Portfolio,
}

internal data class ProofKey(val id: String, val source: Source)
internal data class Proof(val revision: Int, val canApprove: Boolean)

internal interface Proofs {
    fun read(id: String): Proof

    // The store checks the current revision and rights again when applying the change.
    fun approve(id: String, revision: Int)
}

// Resource keys and a rendered panel stand in for a localized UI.
internal enum class Label {
    Review,
    Approve,
}

internal class ProofPanel(
    val primaryLabel: Label?,
    val confirming: Boolean,
    val tapPrimary: () -> Unit,
    val back: () -> Unit,
)
