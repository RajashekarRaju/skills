package resolutions

internal class ResolutionEntry(key: ResolutionKey, resolutions: Resolutions, private val leave: () -> Unit) {
    private val owner = ResolutionOwner(key, resolutions)

    fun render(): ResolutionPanel {
        val state = owner.state
        return ResolutionPanel(
            primaryLabel = state.primary?.label,
            confirming = state.confirming,
            tapPrimary = { state.primary?.let(owner::select) },
            back = { if (state.confirming) owner.cancelReview(state) else leave() },
        )
    }
}
