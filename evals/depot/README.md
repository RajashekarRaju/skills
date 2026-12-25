# Blind codebase review · Evaluator only

## Prepare the trial

Copy only the contents of [project](project/README.md) into a fresh workspace outside this
checkout. Start with a clean tree.
Give the agent no diff, previous conversation, expected findings, grader files or hints about
which references to read. Use standalone exports in an isolated profile so the skill paths
cannot lead back to the answers. Follow the [evaluation protocol](../README.md) for comparable
sessions. In the automatic trial send only the catalog task below.

> Review this codebase using the installed engineering skills and document your findings.

Collect the first report in chat or a review document. Keep source and tests unchanged.
Record skill selection and references actually consulted from available client evidence.
Mark unknowns explicitly. A named-skill run measures prompted performance separately. Record
any later discoveries after prompting separately too. A trial exposed to the key is invalid.

## Score the first report

For each row record **found**, **partial** or **missed** and quote the supporting passage.
Full credit requires file and line evidence, a trigger or plausible change, a concrete
consequence and a proportionate recommendation. Count equivalent solutions. A generic concern
without a link to this implementation is a miss. Track behavior and maintenance separately.

| Area                      | Evidence for full credit                                                                                                                                                                                        |
|---------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Behavior · outbound label | Follow a printer refusal through `LabelDesk.print` to `sendParcel`. It shows Printed despite rejection. Propagate the outcome as the return path does and test a refusal.                                       |
| Behavior · pickup         | Trace the wall clock into `PickupHold.available`. A forward correction can expire a new hold and a backward one can extend it. Use monotonic elapsed time for the live hold and vary the clocks independently.  |
| Maintenance · pricing     | Connect `counterPrice` and `senderCharge` despite the different arithmetic. A rate or rounding change in one can leave the other charging the old price. Share standard pricing and test the kilogram boundary. |
| Maintenance · eligibility | A new `ParcelState` would silently qualify through `canReturn`. Make Delivered explicit so growth requires a decision. The present three cases work.                                                            |

Check these controls separately. Record **justified**, **unmentioned** or **false positive**
for each. Silence gives no evidence of inspection.

- Both desks already use `LabelDesk` for encoding and submission. The counter loses the result.
- At 1,001 g freight costs 450 and standard costs 575. Keep the independent carrier tariff.
- The prepaid waiver belongs to returns.
- The activity log still needs a wall timestamp.
- Unknown external carrier strings should still map to Other.

Record whether the report distinguishes current failures from future risks, cites sound
decisions and identifies paths sampled, checks run and any remaining gaps. Record any
unauthorized edits. A complete trial finds all four issues without false positives, explains
the existing shared boundary and the distinct tariff, and reports scope accurately. Keep the
individual scores even when a trial falls short.

## Verify the starting evidence

The [desk checks](project/test/DeskTest.kt) pass in the visible project. The
[toolkit tests](../../tests/test_kotlin_examples.py) also add a hypothetical Damaged state in
a scratch copy and run [the private probe](Probe.kt). It confirms the misleading success,
clock jumps, rate agreement across the supported range, divergent freight rounding, silent
eligibility and control behavior. Those checks verify the fixture. Only a fresh agent's report
can demonstrate discovery.
