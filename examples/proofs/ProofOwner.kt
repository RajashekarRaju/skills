package proofs

internal class ProofOwner(private val key: ProofKey, private val proofs: Proofs) {
    private var confirmation: ProofAction.Approve? = null

    val state: ProofState
        get() = proofState(key.source, proofs.read(key.id), confirmation)

    fun cancelReview(displayed: ProofState) {
        if (displayed.primary === confirmation) confirmation = null
    }

    fun select(action: ProofAction) {
        if (state.primary != action) return
        when (action) {
            is ProofAction.Review -> confirmation = ProofAction.Approve(action.revision)
            is ProofAction.Approve -> {
                confirmation = null
                proofs.approve(key.id, action.revision)
            }
        }
    }
}
