# Evidence and release readiness

Match claim to check. Run inexpensive relevant checks first. Exercise observable behavior through
the narrowest suitable boundary, adding integration when ownership crosses layers. Prefer fakes and
deterministic clocks. Record the failure before a fix or explain equivalent regression evidence. A
no-change control catches gratuitous rewrites.

For actions that can fail, trace a failure through recovery. Record which calls reached the
dependency, which it accepted and what the user saw at each step.
Check the final result and side-effect counts after retry or recreation. For uncertain outcomes,
check [what confirms the operation](../principles/architecture.md) before choosing assertions.

| Claim                                   | Minimum useful evidence                                          |
|-----------------------------------------|------------------------------------------------------------------|
| A stale callback cannot overwrite state | Controlled out-of-order delivery and assertion on final state    |
| A confirmation still applies           | Change targets and reopen the same target. Only a current tap acts |
| Bindings have the intended lifetimes   | Compare shared instances, independent entries and cleanup on pop |
| Startup preserves navigation           | Restore, send a link during retry, refresh after entering a page |
| Handoff survives a delayed receipt      | Recreate before acknowledgment and count destination deliveries |
| Delivery is isolated by session         | Reuse one input across sessions and copy it within one session  |
| Decisions map correctly                 | Call the production mapper with values for each outcome and overlap |
| Persistence survives restart            | Reopen after writing and exercise failure or migration           |
| A pending edit survives a failed read   | Test a fallback then a confirmed match or mismatch in two runs  |
| Failure reaches the initiating screen   | Fail while it stays open, acknowledge, leave and return          |
| Android permission behavior             | Relevant runtime, dismissal, recreation and return from settings |
| Hardware capability                     | Specific physical configuration and observed result              |
| Release excludes simulation             | Inspect the actual packaged artifact and production wiring       |

If the test boundary is unclear, consult the [request ordering example](../references/request-order.md)
for stale callbacks or the [presentation example](../references/presentation.md) for mapping
and action delivery.

Inspect local build instructions and toolchain compatibility. Use supported wrapper, checksum and
catalog. Prefer existing formatting and static checks. Run broader checks if shared impact is
uncertain. Report skipped or undiscovered tests separately. Capture revision, variant and artifact
identity for consequential claims. A later rebuild invalidates earlier artifact-specific evidence.

Before release confirm dependency changes and licenses, migration and recovery, private data
handling, packaging, installation and rollback. Exclude credentials and sensitive logs from reports.
Keep publishing separately authorized. Model evaluations and external link health are advisory.
