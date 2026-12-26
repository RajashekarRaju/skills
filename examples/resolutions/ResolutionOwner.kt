package resolutions

internal class ResolutionOwner(private val key: ResolutionKey, private val resolutions: Resolutions) {
    private var confirmation: ResolutionAction.Approve? = null

    val state: ResolutionState
        get() = resolutionState(key.source, resolutions.read(key.id), confirmation)

    fun cancelReview(displayed: ResolutionState) {
        if (displayed.primary === confirmation) confirmation = null
    }

    fun select(action: ResolutionAction) {
        if (state.primary != action) return
        when (action) {
            is ResolutionAction.Review -> confirmation = ResolutionAction.Approve(action.revision)
            is ResolutionAction.Approve -> {
                confirmation = null
                resolutions.approve(key.id, action.revision)
            }
        }
    }
}
