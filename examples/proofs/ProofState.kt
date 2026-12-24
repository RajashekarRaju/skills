package proofs

internal sealed class ProofAction(val label: Label) {
    data class Review(val revision: Int) : ProofAction(Label.Review)

    // Each prompt has its own identity, even when the same revision is reopened.
    class Approve(val revision: Int) : ProofAction(Label.Approve)
}

internal data class ProofState(val primary: ProofAction?) {
    val confirming: Boolean get() = primary is ProofAction.Approve
}
