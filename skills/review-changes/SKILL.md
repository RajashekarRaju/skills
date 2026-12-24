---
name: review-changes
description: "Use when reviewing a diff, branch or implementation for correctness, scope, test gaps and standards compliance. A request solely to run a known check is outside this skill."
license: Apache-2.0
metadata:
  author: Raj
---

# Review changes

Read the [working agreement](../../workflows/delivery.md)
and [focused guidance](../../guidelines/testing/evidence.md) relative to the real directory of this
file. Resolve a symlinked skill directory first. If a reference is inaccessible, report the gap.

For Android startup, navigation, entry bindings or lifecycle changes, consult
[Android ownership](../../guidelines/android/runtime.md).

## Procedure

1. Establish the comparison base and requested scope. Inspect tracked, staged and relevant new files
   without staging anything. Separate pre-existing changes.
2. First compare behavior to acceptance criteria. Then inspect changed paths for contract,
   lifecycle, privacy, accessibility and test regressions. Check whether a changed dependency or
   test double hides a caller defect. Trace each suspected defect to a caller. If an action can
   fail, follow a rejected or failed attempt through the handler, actual side effects and visible
   outcome. Check whether the tests would catch a wrong intermediate state.
3. For changed Compose screens, check [state mapping and intents](../../guidelines/compose/state.md)
   even when tests pass. Trace one change through the contract, renderer, handler and test. Show
   where decisions could diverge or ownership is hidden. For a moved decision, check whether
   the old caller still interprets the input. A different file layout alone is fine.
4. Rank actionable findings by impact. Give file, line, triggering condition, consequence and
   smallest repair. Separate optional preferences. Review alone grants no edit authority.

## Evidence

Confirm each finding against actual source and available evidence. If clear, report no findings and
residual risks. Identify self-review explicitly.
