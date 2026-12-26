# Evidence and release readiness

Match claim to check. Run inexpensive relevant checks first. Exercise observable behavior through
the narrowest suitable boundary, adding integration when ownership crosses layers. Prefer fakes and
deterministic clocks. Record the failure before a fix or explain equivalent regression evidence. A
no-change control catches gratuitous rewrites.

Start at the entry point the product uses. When adding an alternative, verify which callers
adopt it. A test that constructs the new owner directly establishes only that path. If the
host is unavailable, report integration separately from the behavior you verified.

Trace failures through recovery. At each rejection or failure, assert which effects have
not started before allowing recovery. Count attempts, accepted operations and completions
separately when they can differ. Check what the user sees at each step. When work can outlive
a caller, hold the result pending across the relevant transition. Check the replacement
caller before releasing the result, then verify the authoritative outcome and count effects.
Repeat after completion when replay is a risk. If the host lacks a required lifetime, separate
the observed loss or replay from the proposed remedy. For uncertain outcomes, check
[what confirms the operation](../principles/architecture.md) before choosing assertions.

| Claim                                   | Minimum useful evidence                                             |
|-----------------------------------------|---------------------------------------------------------------------|
| A stale callback cannot overwrite state | Controlled out-of-order delivery and assertion on final state       |
| A confirmation still applies            | Change targets and reopen the same target. Only a current tap acts  |
| Bindings have the intended lifetimes    | Compare shared instances, independent entries and cleanup on pop    |
| Startup preserves navigation            | Restore, send a link during retry, refresh after entering a page    |
| Handoff survives a delayed receipt      | Recreate before acknowledgment and count destination deliveries     |
| Delivery is isolated by session         | Reuse one input across sessions and copy it within one session      |
| Decisions map correctly                 | Call the production mapper with values for each outcome and overlap |
| Persistence survives restart            | Reopen after writing and exercise failure or migration              |
| A pending edit survives a failed read   | Test a fallback then a confirmed match or mismatch in two runs      |
| Failure reaches the initiating screen   | Fail while it stays open, acknowledge, leave and return             |
| Android permission behavior             | Recreate with prompt open, count attempts and prompts, test dismissal and Settings return |
| Hardware capability                     | Specific physical configuration and observed result                 |
| Release excludes simulation             | Inspect the actual packaged artifact and production wiring          |

If the test boundary is unclear, consult
the [request ordering example](../references/request-order.md)
for stale callbacks or the [presentation example](../references/presentation.md) for mapping
and action delivery.

## Run the project's checks

Start with build instructions and CI, then inspect the wrapper and build configuration for the
applicable modules, variants and tasks. Use the project's supported toolchain and task names.
Follow its wrapper checksum and version catalog where configured.
For example, CI may call a custom quality task that includes formatting and static analysis.
Check what it actually runs before adding separate invocations.

Run the existing formatting check, static analysis, compilation and tests that apply to the change.
Use an existing formatter on in-scope files when edits are authorized. Use check-only commands
for read-only work. Broaden coverage when shared impact is uncertain. For a missing check that
matters, report the gap and propose tool adoption separately.

Record the actual commands, outcomes and scope. Distinguish a failure from a skipped task, a
missing prerequisite or a run that discovered zero tests. Capture revision, variant and artifact
identity for consequential claims. A later rebuild invalidates earlier artifact-specific evidence.

Before release confirm dependency changes and licenses, migration and recovery, private data
handling, packaging, installation and rollback. Exclude credentials and sensitive logs from reports.
Keep publishing separately authorized. Model evaluations and external link health are advisory.
