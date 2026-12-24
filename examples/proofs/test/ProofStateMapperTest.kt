package proofs

fun main() {
    val proof = Proof(3, true)
    for (prompt in listOf(null, ProofAction.Approve(2), ProofAction.Approve(3))) {
        check(proofState(Source.Portfolio, proof, prompt) == ProofState(null))
        check(proofState(Source.Inbox, proof.copy(canApprove = false), prompt) == ProofState(null))
        val state = proofState(Source.Inbox, proof, prompt)
        if (prompt?.revision == 3) {
            check(state.confirming && state.primary === prompt)
        } else {
            check(!state.confirming && state.primary == ProofAction.Review(3))
        }
    }
    println("Passed 9 proof mapping cases")
}
