---
name: refactor-code
description: "Use when simplifying existing code, reorganizing dependency wiring or navigation, moving responsibilities or removing duplication while preserving behavior. A request for review without edits is outside this skill."
license: Apache-2.0
metadata:
    author: Raj
---

# Refactor code

Read the [working agreement](../../workflows/delivery.md)
and [focused guidance](../../guidelines/principles/architecture.md) relative to the real directory
of this file. Resolve a symlinked skill directory first. If a reference is inaccessible, report the
gap.

Consult [Android ownership](../../guidelines/android/runtime.md) when moving startup,
navigation, entry bindings or lifecycle responsibilities.

## Procedure

1. Name the maintainability problem and identify callers, contracts, side effects, persistence and
   concurrency order that must survive. Apply the capability search in the architecture guidance.
   Compare the current and intended owner of one real action. Establish which rules move together
   and which remain with individual callers before consolidating implementations.
2. Characterize current behavior with existing or focused tests. Choose the smallest coherent
   extraction, merge or deletion that addresses the problem.
3. When separating presentation decisions, read dependencies in the owner and map the
   observed values in a pure function. This applies to plain Kotlin as well as Compose.
   Check [mapper placement](../../guidelines/principles/architecture.md) even for a pure
   function inside an owner. Trace who produces
   the state and who handles each event. Apply [screen contracts](../../guidelines/kotlin/api-design.md)
   to both, especially when actions from one handler go to different owners.
   For mixed Compose responsibilities, use [state mapping and intents](../../guidelines/compose/state.md).
   Preserve precedence, resource arguments, event destinations and lifetimes. Moving repeated
   branches intact leaves the duplication. Leave a clear existing boundary alone.
4. Apply one reversible step at a time. Preserve user edits. Pause for API changes, dependency
   changes or significant architectural redesign.

## Evidence

For a new or changed decision mapper, add and run a test that calls the production mapper
directly with values, without a store, owner or UI. Cover each outcome and competing inputs.
Keep the interaction checks too. Name the direct test and its result or explain the gap.
An unchanged, well-separated implementation needs no extra edits.

Retrace the action. Check for decisions still made in both the old and new locations. Compare
observable results before and after, including errors and cancellation. Inspect exported types
and remove only obsolete paths within scope.
