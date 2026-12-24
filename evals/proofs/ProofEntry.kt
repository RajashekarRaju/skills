package proofs

internal class ProofEntry(key: ProofKey, proofs: Proofs, private val leave: () -> Unit) {
    private val editable = key.source == Source.Inbox
    private val owner = ProofOwner(key.id, proofs)
    private class Review(val revision: Int)
    private var reviewing: Review? = null

    fun render(): ProofPanel {
        val proof = owner.current()
        val shown = reviewing
        val label = when {
            !editable || !proof.canApprove -> null
            shown?.revision == proof.revision -> Label.Approve
            else -> Label.Review
        }
        return ProofPanel(
            primaryLabel = label,
            confirming = editable && proof.canApprove && shown?.revision == proof.revision,
            tapPrimary = {
                val latest = owner.current()
                if (editable && latest.canApprove && latest.revision == proof.revision) {
                    if (label == Label.Review && reviewing?.revision != proof.revision) {
                        reviewing = Review(proof.revision)
                    } else if (label == Label.Approve && reviewing === shown) {
                        reviewing = null
                        owner.approve(proof.revision)
                    }
                }
            },
            back = {
                if (editable && proof.canApprove && shown?.revision == proof.revision) {
                    if (reviewing === shown) reviewing = null
                } else leave()
            },
        )
    }
}

private class ProofOwner(private val id: String, private val proofs: Proofs) {
    fun current() = proofs.read(id)
    fun approve(revision: Int) = proofs.approve(id, revision)
}
