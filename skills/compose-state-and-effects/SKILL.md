---
name: compose-state-and-effects
description: "Use when implementing or reviewing Compose screen state mapping and UI intents, or diagnosing state ownership, lost actions, duplicate launches, restoration or effect restarts. A pure color or spacing change is outside this skill."
license: Apache-2.0
metadata:
    author: Raj
---

# Compose state and effects

Read the [working agreement](../../workflows/delivery.md)
and [focused guidance](../../guidelines/compose/state.md) relative to the real directory of this
file. Resolve a symlinked skill directory first. If a reference is inaccessible, report the gap.

Consult [platform lifetimes and storage](../../guidelines/android/runtime.md) when Android
lifecycle, navigation, storage or platform interactions affect state ownership.

## Procedure

1. Identify each state writer and every reader. Separate displayed business facts from ephemeral
   interaction state.
2. Trace related labels, visibility, Back handling and actions back to their inputs. Check whether
   repeated decisions or combined inputs warrant one pure mapper. Leave simple rendering local.
3. For effects, trace initial entry, changed inputs under a stable key, key changes, disposal,
   recreation and platform return. Decide which transitions should repeat work.
4. Use the smallest owner covering required readers. Key effects on restart inputs, keep current
   callbacks fresh and pair registrations with cleanup. Reconcile platform results.

## Evidence

For mapping, test the production function directly and trace an emitted intent to its destination.
Report the lifetime rationale for retained local workflow state and how you checked its reset.
For platform launches, test a repeated tap, recreation while pending and failure to launch.
Assert observable outcomes and document residual loss or replay risk.
