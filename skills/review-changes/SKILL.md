---
name: review-changes
description: "Use for codebase audits, repository-wide quality reviews and reviews of a diff, branch or implementation. Check correctness, maintainability, architecture, scope, test gaps and standards compliance. A request solely to run a known check is outside this skill."
license: Apache-2.0
metadata:
    author: Raj
---

# Review changes

Read the [working agreement](../../workflows/delivery.md)
and [focused guidance](../../guidelines/testing/evidence.md) relative to the real directory of this
file. Resolve a symlinked skill directory first. If a reference is inaccessible, report the gap.

## Procedure

1. Establish scope. For a diff, identify the base, inspect tracked, staged and relevant new files
   without staging anything, and separate pre-existing issues. For a codebase review, include
   existing implementations even on a clean tree. Map modules, entry points, major capabilities
   and shared dependencies. Track cross-cutting operations separately from the features using
   them. Include repeated low-level calls even when each caller is small.
2. **Correctness.** Compare behavior with requirements and caller contracts. Check lifecycle,
   privacy, accessibility and test coverage. Trace suspected defects through the actual caller
   and configured provider. Check whether a failing substitute respects the contract. If
   only a valid substitute or future change exposes the problem, explain the risk and what
   would make it reachable. For a current defect, cite the supported path and its impact.
   Follow a rejected or failed action through the handler, side effects and visible outcome.
   Check whether tests catch wrong intermediate states and whether a changed dependency
   or fake masks a caller defect.
3. **Maintainability and architecture.** Independently inspect
   [capability ownership and mapper placement](../../guidelines/principles/architecture.md).
   In broad reviews, revisit the inventory independently of suspected defects. Sample substantial
   operations in each material area, including those with no named owner. Apply the capability
   search across features. Check for incomplete extractions by comparing each shared contract
   with decisions and direct dependency access remaining in callers. For each sampled decision,
   trace inputs, implementation, consumers and tests. Include startup, navigation and screen
   owners where present. Compare alternative exits from the same state and who does cleanup.
   Flag workflow mapping buried in an owner, shared rules defined in one caller or an
   old caller still interpreting a moved decision. Check discoverability using project terminology.
   Even with one caller, check for substantial rules, lifecycle or recovery buried in wiring
   or rendering. Report demonstrated structural risks even when behavior passes.
4. Before ranking findings in a general review, reconcile each pass separately with the inventory.
   For each material capability and source signal sampled, record a finding, evidence for the
   current design or an explicit gap. A defect in one path leaves its ownership check open.
   Respect narrower requests. Review alone grants no edit authority.

## Follow signals in the source

During both passes, use source evidence to choose specialist guidance, even when the request
names no specialist. Search for these patterns and their project equivalents across the review
scope. A match is a reason to investigate. Verify the risk at actual call sites.

- Module exports → compare dependency declarations with public signatures and downstream
  imports. Which callers rely on transitive access? Check direction and intended visibility.
- Mappings and collection consumers → check [caller contracts](../../guidelines/kotlin/api-design.md).
  Search for catch-alls over closed values and distinguish open inputs. Compare assumptions
  such as first meaning newest with the interface, actual providers and fakes.
- Timestamps, durations, expiry or timers → trace [time](../../guidelines/kotlin/time.md)
  from source through storage and display. Check clock correction and compare conversion,
  rounding and formatting calls across consumers of the same value.
- Jobs, streams or callbacks → check [ordering and lifetime](../../guidelines/kotlin/concurrency.md)
  when work overlaps, completes late or loses its owner.
- Platform calls → locate adapters and trace who decides policy, invokes the API and handles
  results. For Android startup, navigation, entry bindings or lifecycle, consult
  [Android ownership](../../guidelines/android/runtime.md).
- Compose screens → trace [state and intents](../../guidelines/compose/state.md) through contract,
  renderer, handler and test. Compare accessibility semantics across interactive and inactive
  states of the same control. For repeated UI or drawing, compare
  [component responsibilities](../../guidelines/compose/components.md) across callers. Separate
  shared rendering rules from feature content.

For unfamiliar code, start with the operation, data or dependency it uses. Find other consumers,
identify the guarantee they rely on and follow the same reasoning even without a matching example.

## Evidence

Rank verified findings by impact. Give file and line, triggering action or plausible change,
consequence and smallest repair. Cite both sides of a shared rule. Distinguish present defects,
maintenance risks and optional preferences. Use project check-only tasks when execution is in
scope. Identify self-review explicitly.

For a codebase review, close with concise coverage by material area. Cite representative
evidence for sound decisions and justified differences. Name sampled paths, unassessed areas
and missing checks. If interrupted, identify the unfinished pass and resume there when possible.
Limit a no-findings conclusion to inspected scope and state residual risks.
