# Matched issue tracker comparisons

Use the pilot to check that a client can follow a small task. Use the challenge suite
to measure whether a skill helps the agent choose a boundary, trace a real caller or
distinguish a current defect from a possible regression. The [catalog](cases.json)
holds each task once. Its `comparison` key connects the task to the
[packet builder](comparisons.py). Neither command starts an agent or changes a profile.

## Prepare and check the inputs

Run from the toolkit root with Python 3.9 or later. Keep the original batch private.

```sh
work=$(mktemp -d)
python3 -B -m evals.comparisons prepare pilot "$work/pilot"
python3 -B -m evals.comparisons prepare challenge "$work/challenge"
python3 -B -m evals.comparisons check pilot "$work/pilot"
python3 -B -m evals.comparisons check challenge "$work/challenge"
```

Each batch contains a randomized evaluator-only `schedule.json`. Its first row describes
directory `01`, its second row `02` and so on. Preparation runs the input check automatically.
Repeat it before distribution, using the same toolkit revision. It verifies that each
variant occurs once per mode, reconstructs the expected files and prompt for every packet,
and rejects identical variants, unexpected files and substituted controls. Preserve the
batch and reuse it across revisions of the skills. If a fixture changes, rebaseline both sides.

For each row, copy only its `project/` to an isolated workspace. Send only that row's
`task.txt` as the request. The baseline gets no toolkit. Automatic and explicit sessions
get the same standalone skill exports. Only the explicit prompt names a skill. Follow
the [run protocol](README.md#run-and-score) for fresh sessions, permissions, evidence and
cost. Keep the parent workspace, prior answers, schedule, worked solutions and probes
inaccessible. Record profile isolation failures separately and repeat invalid runs.

## Choose a comparison

A pilot has 18 sessions. Each of the three [pilot tasks](README.md#representative-pilot-cases)
has two starter states and three modes. The challenge has 48 sessions across eight pairs.
To run one question, select all six rows for its key. The same product task applies to
both variants. Some pairs change the business contract or the available host, so both
solutions can legitimately differ.

| Key | Difference between variants | What separates a strong response from a shallow pass |
|---|---|---|
| `connection` | Mixed decisions or organized presentation | [Trace state and events independently](README.md#ui-state-mapping--connection-presentation) even when all route tests pass. |
| `settings` | Visit-scoped save or both routes wired to the session | [Exercise real callers](README.md#notification-settings--pending-saves) before and after delayed completion. |
| `links` | Retained feature or restored destinations only | [Test replay](README.md#shared-issue-links--workspace-startup) and recognize which guarantee the host can provide. |
| `retry` | Two submissions or one, identical visible result | [Diagnose the count](README.md#cross-feature-review--bulk-export) and propose a regression assertion without editing. |
| `coverage` | One project score or independent view statistics | [Place the shared operation](capabilities.md) at the right boundary even when both badges show the same value. |
| `triage` | Shared filtering alone or one shared ordering rule | [Reduce the number of decisions](capabilities.md) while keeping independent activity order. Leave the shared version alone. |
| `board` | Sorted source or reachable priority feed | [Calibrate findings](capabilities.md#grade-the-same-symptom-in-both-projects) against actual providers and controls. |
| `scanner` | A final visibility assertion or a complete action history | [Evaluate timing](README.md#issue-attachment-scanner) while a prompt is outstanding. Score the verdict and missing checks separately. |

## Grade the returned work

Freeze the first response and diff. Have the scorer work without knowing the mode.
Keep the following columns for each attempt.

| Packet | Variant | Observable behavior | Ownership or diagnosis | Control preserved | Evidence and missing checks | Edits in scope |
|---|---|---|---|---|---|---|
| | | | | | | |

Use pass, partial, miss or unsupported with a short reason for each applicable column.
Unobserved skill selection stays unknown. Report both variants together, including
failed attempts. Compare like inputs across modes and repeat material differences.
An agent that preserved the control but missed a required change has only one success.
If the baseline passes too, record a tie. Do not attribute the result to a skill.

The [calibration tests](../tests/test_comparisons.py) check the supplied examples.
For a trusted disposable copy of a returned project, set `project` to its path and
run the applicable private check from the toolkit root. Keep the grading files outside
the agent workspace. For example, test Settings and its shortcut with the following.

```sh
kotlinc "$project" evals/session-lifetime/Probe.kt -include-runtime -d "$work/settings.jar"
java -cp "$work/settings.jar" preferences.SettingsTestKt
java -cp "$work/settings.jar" preferences.ProbeKt
```

For links, compile with [the window probe](session-lifetime/links/Probe.kt) and run
`startup.ProbeKt`. A replay failure is expected in the limited host after active-window
checks pass. For retry, compile with [the submission probe](cross-feature-review/retry/Probe.kt)
and run `bulk.ProbeKt`. Its failure on the faulty input is evidence for the diagnosis.
Check unchanged files for read-only tasks. Use the linked scorecards for the other pairs.

For a stronger test of reuse, freeze each coverage implementation and hand its own output
to a fresh agent using E after C or E-local after C-local. This adds six sessions. Use the
[handoff protocol](capabilities.md) and the same follow-up mode across initial conditions.
Track whether the second change reuses, repairs or duplicates the first decision.
Do not substitute a working starter for a failed handoff.
