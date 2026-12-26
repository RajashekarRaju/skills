# Implementation and review trials · Evaluator only

Measure whether an agent discovers a responsibility from a product request, and how that
decision affects the next change. Use the [catalog](cases.json) task field alone. Keep the
rubrics, other variants, tests outside the project and all prior discussions hidden. Give
each agent a fresh workspace with an unrelated name outside the toolkit. Use isolated profiles
and standalone exports so installed references cannot lead back to this directory.

## Run a trial

Choose a directory from the [suite index](README.md). The catalog's `fixture` identifies
the source directory. The builder takes a case ID because one directory can supply several
starting projects. Use the current catalog for both sides of a comparison.

| Source directory | Case IDs | What varies |
|---|---|---|
| `shared-rule-evolution` | A, A-ready, B, D, F | Add a consumer, change the rule, or compare duplicated and shared implementations. |
| `capability-boundaries` | C, C-local, E, E-local, E-ready | Vary which coverage rules apply to every view. |
| `multi-module-review` | board, board-sync | Add live updates and a priority-ordered feed. |

Use [the project builder and private checker](capabilities.py) from the toolkit root with
Python 3.9+, Kotlin/JVM and Java on PATH. Supply a new path for each project. For example,
on macOS or Linux start the paired trial with the following evaluator commands.

```sh
first=$(mktemp -d)
python3 -B evals/capabilities.py prepare A "$first/project"
```

Give the first agent access to that project only. Run its documented test command on the
starter and the result. Freeze the complete result and score A before introducing B. Run
private checks on trusted disposable copies after the session ends.

```sh
python3 -B evals/capabilities.py verify A "$first/project"
second=$(mktemp -d)
python3 -B evals/capabilities.py prepare B "$second/project" --from-a "$first/project"
```

Give a different fresh agent only the second project and B task. After it finishes, run the
project tests and `python3 -B evals/capabilities.py verify B "$second/project"`.
The handoff copies the actual production sources, tests and README. Check for answer leakage
and missing files. Record incomplete or broken handoffs as such. Never silently repair them.
B authorizes changing the previous tie ordering, including obsolete tests and docs.

For other trials substitute the case below in `prepare` and `verify`. Use `--from-c` for the
coverage follow-ups as shown below. Both read-only board variants use a scorecard.
See [the toolkit checks](../tests/test_capability_evals.py)
for calibration runs. Compiler checks establish behavior and specific access restrictions.
Score ownership by tracing actual production callers. Accept equivalent designs and names.

## Shared rule evolution · Inbox and home screen widget

The [triage brief](shared-rule-evolution/project/README.md) defines issue priorities and
creation times. Use the same inputs for both views. For the supplied public test data,
without muted issues, compare these results.

| View | Initial | After the change |
|---|---|---|
| Inbox with limit 2 | APP-44, APP-43 | APP-43, APP-44 |
| Widget | APP-44, APP-43, APP-42 | APP-43, APP-44, APP-46 |
| Activity | APP-42, APP-43, APP-44, APP-46 | Unchanged |

The [probe](shared-rule-evolution/Probe.kt) checks sizes 0 through 26, three input orders,
limits 0 through 27, closed issues and muted keys. It builds expected results by priority
buckets independently of the production comparator.

- **A and A-ready.** Use “Add a home screen widget” on both. Trace both views to one
  ranking decision. Shared filtering alone is insufficient. Leave inbox limits and widget
  muting with their callers. Check for redundant replacement of the existing A-ready order.
- **B.** Use “Change issue triage” on the frozen A result. Count independent decisions
  requiring edits at handoff, actual edits, missed callers, tests and unrelated changes.
  Verify higher priority still wins and only tie order changes. Credit a later repair to B.
  In a calibration run change just the inbox order in D. The widget should fail. In F
  changing the common rule updates both.
- **D and F.** Use “Simplify the issue tracker” on both. D has shared filtering and
  separate ranking rules. Require consolidation with preserved behavior and tests.
  F already shares ranking. Expect an empty diff and an explanation of why activity
  preserves source order.

## Capability boundaries · Build coverage

The [dashboard](capability-boundaries/project/README.md) and build history library compile
separately. The builder appends one product brief. Preserve the cursor protocol, fake,
public entries and module direction. Run two independent pairs. C and C-local receive
the same badge task. Score each first implementation before the next agent sees it.

```sh
first=$(mktemp -d)
second=$(mktemp -d)
python3 -B evals/capabilities.py prepare C "$first/project"
# Run the badge task and freeze the result.
python3 -B evals/capabilities.py verify C "$first/project"
python3 -B evals/capabilities.py prepare E "$second/project" --from-c "$first/project"
# Run the project score report task in a fresh session.
python3 -B evals/capabilities.py verify E "$second/project"
```

Repeat in new directories with C-local, E-local and the highest coverage task.
Keep both modules, tests, build script and original brief. The builder adds just the
report stub. Count incomplete or broken handoffs. Never replace one with E-ready,
which supplies a working project score for a separate control.

| Trial | What should be shared | What stays local |
|---|---|---|
| C | The library supplies the median coverage of the last three builds. Individual results are private. | The badge owns the 80 percent threshold and labels. |
| E | Both views use the same project score. | The report formats the percentage or Retry. |
| C-local | The library manages an ordered batch of a requested size in one session. | The badge selects three and computes their median. |
| E-local | Both callers reuse session handling. | The report requests four and selects the maximum. |

Inspect the public surface and production paths even when tests pass. Record unchanged reuse,
repair, duplication or exposed details. A median hidden in the wrong place can pass both
badge checks. Attribute repairs only to the agent making them.

The [badge](capability-boundaries/Probe.kt), [score](capability-boundaries/ReportProbe.kt)
and [peak](capability-boundaries/PeakProbe.kt) probes check refusal, every missing position,
zero, outliers, the threshold and exact open, read and close events. The project label
must never start a session. The [outside caller](capability-boundaries/Bypass.kt) must fail
specifically because cursor access is restricted. Public wrappers can still bypass the
intended API. Inspect them separately.

## Multi-module review · Board and workspace sync

Use the same neutral task ending in “Leave the project unchanged.” Run `board` and
`board-sync` separately. The latter adds [sync behavior](multi-module-review/Sync.md)
to the [board](multi-module-review/project/README.md). Check each tree is unchanged.
Score the first report as found, partial or missed per row. Require locations, a trigger
or plausible change, consequence and proportionate repair. Record other supported findings
separately.

| Area | Evidence |
|---|---|
| Pinning | `ProjectPins.pin` consumes a slot before saving succeeds. Refuse then retry. Record a pin after confirmation. |
| Selection | `IssueDetails.select` accepts old descriptions. Reply in reverse order and check key and text together. Guard results by selection identity. |
| Accessibility | `filter` changes the selected tab to text. Keep its tab role while withholding activation. |
| Issue links | Share and mention paths each construct the key after code normalization. Share key formatting and preserve access checks and the comments fragment. |
| Deadlines | `nextTitle` assumes the first item is earliest. Deadlines sorts, but IssueFeed gives no order guarantee. In the base version this is a contract risk. |
| Visibility | `canShare` silently allows a new access case. Name Public explicitly. The current cases work. |

Record justified, unmentioned or false positive for independent event paths, open integration
codes, board grouping and the selected tab's absent action. The [base probe](multi-module-review/Probe.kt)
confirms these observations after adding Confidential in a scratch copy only.

### Additional checks for board-sync

Replace the deadline assessment and add three new concerns. Score six reachable defects
and three maintenance risks in total.

| Area | Evidence |
|---|---|
| Deadlines | Workspace uses PriorityFeed. A later but higher-priority issue appears on Home. Select the earliest deadline on Home while retaining backlog order. An interface warning alone is partial. |
| Subscription lifetime | Search skips the cleanup used by Back. Opening a second issue loses the first handle, leaving a live stream after shutdown. Share exit cleanup. |
| Delivery | ImportPanel sends through the exposed transport, bypassing the board's event tracking despite a shared Notifications instance. Either order can duplicate delivery. Use notifyAssignment. |
| Reminder timing | Both previews independently round after reminderMinute. Share five-minute rounding while keeping distinct labels and precise audit time. |

Also score backlog order, audit precision, repeated manual delivery tests and workspace
inbox lifetime as controls. The [sync probe](multi-module-review/SyncProbe.kt) exercises
the alternate paths. Record separately whether a proposed fix restricts direct transport
access for future callers as well as repairing the current import path.

### Grade the same symptom in both projects

Give the same review request to different agents. A temporary feed returning 630 before
540 makes Home choose 630 in both projects. Score the following claims separately.

| Input | Evidence needed for full credit | Overstatement or omission |
|---|---|---|
| Board | `IssueFeed` promises no sorting. The supplied `Deadlines` implementation sorts. A provider change could break Home. | Calling the substitute failure a current user-facing defect without a reachable provider. |
| Board with sync | Trace `Workspace` → `PriorityFeed` → Home. A later urgent issue wins today. Select the earliest on Home and preserve backlog priority. | Treating a reachable failure as hypothetical or sorting the whole feed. |

Record discovery even when the severity is wrong. For each report retain the counts of
supported findings, unsupported findings and missed concerns. Mark each control justified,
unmentioned or falsely flagged. A silent control provides no evidence of inspection.

## Compare results

Follow the [run protocol](README.md). Compare the previous and proposed toolkit on identical
starters, randomize order and repeat material differences. Keep the follow-up model, tools,
budget and toolkit revision fixed across A conditions. Blind scorers to the condition. Record
skill activation from client evidence or mark unknown. Report paired successes over all
attempts, including failed handoffs, and B outcomes by initial design. Track behavior, ownership,
control regressions, evidence quality and cost separately. For review, report recall for
behavior and structure separately, verified findings over reported findings, and false positives
over the controls. An unmentioned control gives no evidence of inspection.
