# Compose state and effects

## From evidence to screen state

MUST keep domain decisions, sorting, eligibility, business validation, repositories, persistence
and side effects outside rendering. DEFAULT to immutable screen state derived by the existing
owner, typically a ViewModel. Preserve the existing source of truth. Use the same mapping for
initial and subsequent snapshots. Choose a scope and sharing policy for the consumer's lifetime.
Preserve that lifetime during extraction and avoid a second mutable copy.

For each local state value added or retained in a changed workflow, including remembered
platform observations, MUST explain in code or the handoff what it holds, why the UI owns it
and when it resets or restores. For example, a visible screen can cache an observation while
subscribed if it reads the current value again on re-entry or source replacement. Verify that
the old source stops affecting the screen. Keep launchers and live reads at the UI boundary.
Pass observations as values to a pure decision function on initial display and callbacks.

Keep a workflow's draft, validation, steps, confirmations and pending write outcome with the
owner that decides the next transition. Expose one coherent view of the workflow. Save only
the inputs needed to recover it. A screen can keep a scroll controller locally while its owner
retains the position needed across visits.

When several inputs determine related copy, status, visibility or enabled actions, or branches
repeat a decision, use a named pure function, typically in `<Screen>StateMapper.kt`. Follow
[mapper placement](../principles/architecture.md) for workflow decisions and shared callers.
Map one coherent snapshot to a typed result. Reuse an authoritative outcome when available.
Otherwise preserve the established precedence of overlapping inputs in one place. Cover closed
outcomes exhaustively and distinguish absent, unknown and failed values where meaningful.

Select related resource keys, formatting arguments and action availability together. Test the
mapper directly for each outcome and overlap, including when arguments must be absent. Use the
project's resource types. Resolve strings and format values for the current locale in composition.
Keep Context out of the mapper and domain, and avoid caching localized strings in a ViewModel.
Agree on any needed resource contract extension first.

Map decisions that govern behavior even when the check is one comparison. Expose whether Back
is intercepted, a confirmation is visible or a selection is still actionable. When the label and
command change together, select one typed action with its resource key. Reuse the decision in
content and handlers. Keep callbacks out of pure mapping. Before a consequential command, the
owner checks that the prompt is still active and its target is current and eligible.

If the boundary between mapping, rendering and event handling is unclear, consult the
[worked presentation example](../references/presentation.md). Skip it for local rendering
or effect-only changes.

## Rendering and intents

Use [Kotlin contracts](../kotlin/api-design.md) and [feature placement](../principles/architecture.md)
when organizing the screen. Consult the same architecture guidance for what confirms progress
or a restored edit. The route binds dependencies, observes with lifecycle awareness on
Android and handles host actions such as Back and platform launches. Stateless content renders
the mapped values and emits UI intents through callbacks. Forward application intents to the
state owner to dispatch domain commands.
Handle synchronous navigation directly. For asynchronous effects define delivery and restoration.

Show actionable failures where the user initiated the action while that destination is visible.
When destinations share an owner, identify which one presents the error and when it clears.
If the user leaves before completion, follow the product's delivery policy. Check that returning
doesn't replay an acknowledged notice or hide an unresolved failure.

Keep simple display choices, layout, focus, drawing, gestures and transient visuals local when
no other owner coordinates them. Extract complex geometry into testable pure functions.
A ViewModel should not compute pixels from window dimensions.

## Lifetimes and effects

Use remember for composition lifetime and rememberSaveable for small restorable UI values.
If an owner outlives a route, report visibility when it matters and let the owner reconcile
current inputs. Avoid effects that send a mapped decision back to its producer to decide again.

Use LaunchedEffect for work tied to presence and meaningful restart keys, DisposableEffect for paired
registrations, rememberUpdatedState for changing callbacks that must not restart work and a
composition scope for UI work triggered by gestures.

For an external prompt, track identity, intent and actual platform outcome separately. Clearing
before launch reduces replay but allows loss. Clearing after launch risks duplication. Reconcile
actual state on return and handle launch failure explicitly. Never promise exactly-once delivery
from an event stream. Exercise duplicate taps, disposal, recreation, denial, failure and recovery.
