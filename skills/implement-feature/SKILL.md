---
name: implement-feature
description: "Use when delivering an approved feature across application layers, including startup, navigation, state ownership, integration and verification. Investigation-only or design-only requests are outside this skill."
license: Apache-2.0
metadata:
    author: Raj
---

# Implement a feature

Read the [working agreement](../../workflows/delivery.md)
and [focused guidance](../../guidelines/principles/architecture.md) relative to the real directory
of this file. Resolve a symlinked skill directory first. If a reference is inaccessible, report the
gap.

Consult [platform lifetimes and storage](../../guidelines/android/runtime.md) when Android
lifecycle, navigation, storage or platform interactions affect the feature.
Use [time guidance](../../guidelines/kotlin/time.md) when behavior depends on timestamps,
elapsed intervals or calendar rules.

## Procedure

1. Translate requirements into observable acceptance examples. Inspect the nearest approved feature
   and current changes. For substantial work, apply the capability search in the architecture
   guidance before choosing files or dependencies. For new behavior, establish the contract
   before wiring the first caller. For extensions, identify what the existing owner lacks
   and whether callers already supply that behavior.
   Resolve material unknowns before dependent work.
2. Before wiring, trace the smallest complete path from intent through owner and storage to
   rendered outcome. For multi-screen work, decide what crosses each entry and what stays local.
   For state that survives recreation, name the retaining owner and the event that releases it.
   Keep per-session delivery history off incoming values. If retention is unsupported, flag
   the gap before promising replay protection.
   Identify supplied boundaries and check the working agreement before changing any guarantee.
   Plan in conversation only when the sequence or risk warrants it.
3. For a Kotlin contract change or mapping of closed outcomes, read
   [Kotlin contracts and mappings](../../guidelines/kotlin/api-design.md). For Compose screen
   contracts, also read [state mapping and intents](../../guidelines/compose/state.md) before
   wiring the content.
4. Implement the complete path including relevant loading, failure, recovery, restoration and
   documentation. Use existing dependencies. Refactor only affected code.

## Evidence

Exercise the accepted behavior through the real integration boundary where available. Drive
interactions from the caller and observe what reaches the dependency. If the action can fail,
exercise failure and recovery from the initiating screen or caller. Review the full patch for
unapproved contract changes and unrelated work.

Before finishing, [run the applicable project checks](../../guidelines/testing/evidence.md) and
report any gaps.

- For a capability added, extended or moved, locate its implementation, callers and tests by
  name. Check that affected callers use the contract and leave its shared decisions to the owner.
- For per-session delivery, test the same input instance in two independent sessions and
  an equivalent copy in the original session. Count actual deliveries in each.
- For presentation changes, trace one interaction to its test. Add and run a direct test
  of any new or changed decision mapper with plain inputs, including overlapping cases.
- For mutable state kept in composition, including a remembered observation, include a
  sentence in the final response naming the value, why it belongs there and what resets
  or restores it. Verify that boundary.
