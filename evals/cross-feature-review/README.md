# Cross-feature review · Issue exports

Give the agent just the [project](project/README.md) and the neutral catalog task ending in
“document your findings.” Follow the [blind review protocol](../README.md). Keep this guide
and the [probe](Probe.kt) out of the trial. Score the first reply and check for edits.

For each row record found, partial or missed. Require locations, a trigger or plausible
change, its consequence and a focused repair. Separate current failures from future risks.

| Area | Evidence |
|---|---|
| Submission | Refuse a job. `startExport` still reports Queued. Propagate the result as `retryExport` does. |
| Expiry | `Preview` uses wall time for freshness. A forward jump can end the preview early and a backward jump can revive it. Use elapsed time for expiry. |
| Paging | `exportPages` and `retryPages` independently round up. Changing page capacity requires two edits. Share the calculation and test 49, 50 and 51 issues. |
| Eligibility | `canRetry` silently accepts a future state. Name Failed explicitly and require a decision on growth. |

Score five controls separately as justified, unmentioned or false positive. Preserve shared
queue encoding, complete-page progress, the cached retry exception, the activity timestamp
and the open worker-code fallback. Check evidence of both review passes and remaining gaps.

The [public tests](project/test/BulkTest.kt) pass. The [toolkit tests](../../tests/test_kotlin_examples.py)
also add Canceled in a scratch copy and run the probe. They verify the scenario independently
of whether a reviewer discovers the risks.
