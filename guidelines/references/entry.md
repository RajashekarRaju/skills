# Worked example · Who owns a resolution review?

A maintainer can approve a resolution from the inbox. The archive opens the same resolution for reading.
Back dismisses an open confirmation before leaving. These excerpts from `examples/resolutions` use
synchronous Kotlin and a simulated panel. Adapt names and wiring to the project.

## What crosses the entry?

The destination supplies an ID and the originating surface. The entry receives a shared store
from the composition root. Each new entry owns its own review. The host supplies only the exit
action. Binding the two fields directly would preserve the same meaning. Deciding that an inbox
visit permits editing here would move feature policy into navigation.

`ResolutionEntry.kt`

```kotlin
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
```

## Which decision is shared?

One typed action identifies both the resource key and the revision the user saw. The renderer
and Back handler use the same confirmation decision. Resolve the key in the current UI locale.

`ResolutionState.kt`

```kotlin
internal sealed class ResolutionAction(val label: Label) {
    data class Review(val revision: Int) : ResolutionAction(Label.Review)

    // Each prompt has its own identity, even when the same revision is reopened.
    class Approve(val revision: Int) : ResolutionAction(Label.Approve)
}

internal data class ResolutionState(val primary: ResolutionAction?) {
    val confirming: Boolean get() = primary is ResolutionAction.Approve
}
```

`ResolutionStateMapper.kt`

```kotlin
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
```

## What happens between display and approval?

The owner creates one approval object per prompt and keeps it across renders. Reopening the
same revision creates a different object. A late tap or Back from the canceled prompt cannot
approve or dismiss the new one. This identity works in memory. Across serialization, use an
explicit attempt ID if callbacks can survive. The owner rechecks the revision and rights,
and the store checks both again when committing to protect against concurrent changes.

`ResolutionOwner.kt`

```kotlin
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
```

The entry tests open the same resolution twice. Starting a review in one entry leaves the other
independent. Approving a revision updates both on their next render. A separate mapper test
covers read-only visits, permission changes and stale revisions. These checks model entry
identity in memory. Android recreation and process restoration require their own host checks.
