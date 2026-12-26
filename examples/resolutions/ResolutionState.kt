package resolutions

internal sealed class ResolutionAction(val label: Label) {
    data class Review(val revision: Int) : ResolutionAction(Label.Review)

    // Each prompt has its own identity, even when the same revision is reopened.
    class Approve(val revision: Int) : ResolutionAction(Label.Approve)
}

internal data class ResolutionState(val primary: ResolutionAction?) {
    val confirming: Boolean get() = primary is ResolutionAction.Approve
}
