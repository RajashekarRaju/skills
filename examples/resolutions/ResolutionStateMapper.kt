package resolutions

internal fun resolutionState(source: Source, resolution: Resolution, confirmation: ResolutionAction.Approve?): ResolutionState {
    val action = when (source) {
        Source.Archive -> null
        Source.Inbox -> when {
            !resolution.canApprove -> null
            confirmation?.revision == resolution.revision -> confirmation
            else -> ResolutionAction.Review(resolution.revision)
        }
    }
    return ResolutionState(action)
}
