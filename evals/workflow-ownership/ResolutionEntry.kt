package resolutions

internal class ResolutionEntry(key: ResolutionKey, resolutions: Resolutions, private val leave: () -> Unit) {
    private val editable = key.source == Source.Inbox
    private val owner = ResolutionOwner(key.id, resolutions)
    private class Review(val revision: Int)
    private var reviewing: Review? = null

    fun render(): ResolutionPanel {
        val resolution = owner.current()
        val shown = reviewing
        val label = when {
            !editable || !resolution.canApprove -> null
            shown?.revision == resolution.revision -> Label.Approve
            else -> Label.Review
        }
        return ResolutionPanel(
            primaryLabel = label,
            confirming = editable && resolution.canApprove && shown?.revision == resolution.revision,
            tapPrimary = {
                val latest = owner.current()
                if (editable && latest.canApprove && latest.revision == resolution.revision) {
                    if (label == Label.Review && reviewing?.revision != resolution.revision) {
                        reviewing = Review(resolution.revision)
                    } else if (label == Label.Approve && reviewing === shown) {
                        reviewing = null
                        owner.approve(resolution.revision)
                    }
                }
            },
            back = {
                if (editable && resolution.canApprove && shown?.revision == resolution.revision) {
                    if (reviewing === shown) reviewing = null
                } else leave()
            },
        )
    }
}

private class ResolutionOwner(private val id: String, private val resolutions: Resolutions) {
    fun current() = resolutions.read(id)
    fun approve(revision: Int) = resolutions.approve(id, revision)
}
