package proofs

internal fun proofState(source: Source, proof: Proof, confirmation: ProofAction.Approve?): ProofState {
    val action = when (source) {
        Source.Portfolio -> null
        Source.Inbox -> when {
            !proof.canApprove -> null
            confirmation?.revision == proof.revision -> confirmation
            else -> ProofAction.Review(proof.revision)
        }
    }
    return ProofState(action)
}
