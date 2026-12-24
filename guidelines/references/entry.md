# Worked example · Who owns a proof review?

A designer can approve a proof from the inbox. The portfolio opens the same proof for reading.
Back dismisses an open confirmation before leaving. These excerpts from `examples/proofs` use
synchronous Kotlin and a simulated panel. Adapt names and wiring to the project.

## What crosses the entry?

The destination supplies an ID and the originating surface. The entry receives a shared store
from the composition root. Each new entry owns its own review. The host supplies only the exit
action. Binding the two fields directly would preserve the same meaning. Deciding that an inbox
visit permits editing here would move feature policy into navigation.

`ProofEntry.kt`

```kotlin
internal class ProofEntry(key: ProofKey, proofs: Proofs, private val leave: () -> Unit) {
    private val owner = ProofOwner(key, proofs)

    fun render(): ProofPanel {
        val state = owner.state
        return ProofPanel(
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

`ProofState.kt`

```kotlin
internal sealed class ProofAction(val label: Label) {
    data class Review(val revision: Int) : ProofAction(Label.Review)

    // Each prompt has its own identity, even when the same revision is reopened.
    class Approve(val revision: Int) : ProofAction(Label.Approve)
}

internal data class ProofState(val primary: ProofAction?) {
    val confirming: Boolean get() = primary is ProofAction.Approve
}
```

`ProofStateMapper.kt`

```kotlin
internal fun proofState(source: Source, proof: Proof, confirmation: ProofAction.Approve?): ProofState {
    val action = when (source) {
        Source.Portfolio -> null
        Source.Inbox -> when {
            !proof.canApprove -> null
            confirmation?.revision == proof.revision -> confirmation
            else -> ProofAction.Review(proof.revision)
        }
    }
    return ProofState(action)
}
```

## What happens between display and approval?

The owner creates one approval object per prompt and keeps it across renders. Reopening the
same revision creates a different object. A late tap or Back from the canceled prompt cannot
approve or dismiss the new one. This identity works in memory. Across serialization, use an
explicit attempt ID if callbacks can survive. The owner rechecks the revision and rights,
and the store checks both again when committing to protect against concurrent changes.

`ProofOwner.kt`

```kotlin
internal class ProofOwner(private val key: ProofKey, private val proofs: Proofs) {
    private var confirmation: ProofAction.Approve? = null

    val state: ProofState
        get() = proofState(key.source, proofs.read(key.id), confirmation)

    fun cancelReview(displayed: ProofState) {
        if (displayed.primary === confirmation) confirmation = null
    }

    fun select(action: ProofAction) {
        if (state.primary != action) return
        when (action) {
            is ProofAction.Review -> confirmation = ProofAction.Approve(action.revision)
            is ProofAction.Approve -> {
                confirmation = null
                proofs.approve(key.id, action.revision)
            }
        }
    }
}
```

The entry tests open the same proof twice. Starting a review in one entry leaves the other
independent. Approving a revision updates both on their next render. A separate mapper test
covers read-only visits, permission changes and stale revisions. These checks model entry
identity in memory. Android recreation and process restoration require their own host checks.
