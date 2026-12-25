# Caller contracts

Identify callers and describe inputs, valid absences, output, side effects, ordering, cancellation
and failure. Inspect the owning module before exposing a type. DEFAULT to the least visibility a
real caller needs. Keep framework types at integration boundaries. Avoid universal repository
interfaces or service classes for pure functions.

## Decide from call sites

Use a member for intrinsic behavior, a narrow extension where the receiver makes the operation
clear, a top-level function for independent transformations and a collaborator when dependencies or
state need ownership. Consider a value class when two IDs can be swapped silently. Verify boxing,
Java access, validation, stored representation and migrations before changing existing signatures.
Keep shared contracts platform independent. Add platform bindings only for real variation.

Keep constants private to their owner. For constants used only by one ViewModel, including
saved state keys, DEFAULT to its private companion. Keep shared keys with their contract.
Preserve persisted values when moving declarations and follow equally clear project conventions.

Preserve unknown versus zero. Prefer smart casts and clear early returns, retaining cleanup
guarantees. Use guard syntax only when supported by the configured language level. Treat bad
programmer arguments separately from expected domain failure. Unsupported capability should be
observable, even when default methods exist.

## Map closed outcomes

When mapping a closed Kotlin enum, sealed type or Boolean, prefer a subject-based `when` expression
with explicit branches and no catch-all. The compiler then reports unhandled cases when the type
grows. Group cases with the same result. Include `null` explicitly for a nullable subject, or
resolve absence first where the contract defines its meaning. Use `if` for ordinary binary
conditions. Use an intentional fallback for open inputs such as unknown server strings.

Keep overriding conditions and their precedence visible. Evaluate an independent override before
the closed mapping when that preserves the contract. Test each outcome and meaningful overlaps,
including when an override wins and when it stops applying. Compile affected callers after adding
a case. The [worked issue status example](../references/issue-status.md) shows a closed mapping, an
independent override and a separate open input.

## Screen contracts

Decide state and event placement independently. Follow equally discoverable local conventions.

- **State.** When a mapper or state owner produces a model that a screen consumes, or several
  views share it, DEFAULT to a top-level type in its own `<Screen>State.kt`. Keep the transformation
  in the mapper. A private rendering detail used by one implementation can stay in that file.
- **Events.** When several intents share a handler, carry different payloads or branch between
  host and application actions, DEFAULT to a typed contract in its own `<Screen>Event.kt` beside
  the state. Nest sealed variants under their parent. Keep simple, independent callbacks when
  callers can wire them directly without a shared decision. A separate state file does not
  require an event type.

Use the narrowest useful visibility. A pure transformation rarely needs a mapper class or
interface. For concrete call sites, see the
optional [presentation example](../references/presentation.md).

## Acceptance

Check source compatibility including named arguments, binary compatibility for published consumers,
observable semantics and storage compatibility independently. Review API changes with the owner.
Compile and exercise affected consumers where possible. Keep an already-correct boundary intact.
