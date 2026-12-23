---
name: implement-feature
description: "Use when delivering an approved feature across application layers, including integration, error paths and verification. Investigation-only or design-only requests are outside this skill."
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

## Procedure

1. Translate requirements into observable acceptance examples. Inspect the nearest approved feature
   and current changes. Resolve material unknowns before dependent work.
2. Trace the smallest complete path from intent through owner and storage to rendered outcome.
   Identify supplied boundaries and check the working agreement before changing any guarantee.
   Plan in conversation only when the sequence or risk warrants it.
3. For a new or changed Compose screen contract, read [Kotlin contract placement](../../guidelines/kotlin/api-design.md)
   and [state mapping and intents](../../guidelines/compose/state.md) before wiring the content.
4. Implement the complete path including relevant loading, failure, recovery, restoration and
   documentation. Use existing dependencies. Refactor only affected code.

## Evidence

Exercise the accepted behavior through the real integration boundary where available. Drive
interactions from the caller and observe what reaches the dependency. If the action can fail,
exercise failure and recovery from the initiating screen or caller. Review the full patch for
unapproved contract changes and unrelated work. For presentation changes, trace one real
interaction and its test by name using the architecture guidance.
