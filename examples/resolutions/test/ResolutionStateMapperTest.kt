package resolutions

fun main() {
    val resolution = Resolution(3, true)
    for (prompt in listOf(null, ResolutionAction.Approve(2), ResolutionAction.Approve(3))) {
        check(resolutionState(Source.Archive, resolution, prompt) == ResolutionState(null))
        check(resolutionState(Source.Inbox, resolution.copy(canApprove = false), prompt) == ResolutionState(null))
        val state = resolutionState(Source.Inbox, resolution, prompt)
        if (prompt?.revision == 3) {
            check(state.confirming && state.primary === prompt)
        } else {
            check(!state.confirming && state.primary == ResolutionAction.Review(3))
        }
    }
    println("Passed 9 resolution mapping cases")
}
