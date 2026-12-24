package proofs

internal class ProofEntry(key: ProofKey, proofs: Proofs, private val leave: () -> Unit) {
    private val owner = ProofOwner(key, proofs)

    fun render(): ProofPanel {
        val state = owner.state
        return ProofPanel(
            primaryLabel = state.primary?.label,
            confirming = state.confirming,
            tapPrimary = { state.primary?.let(owner::select) },
            back = { if (state.confirming) owner.cancelReview(state) else leave() },
        )
    }
}
