# Issue tracker · Engineering evaluations

The team uses the Mobile workspace to triage, discuss and resolve issues. Follow
[APP-42, Fix icon](TrackerFlow.kt), from an offline launch to a posted coverage result,
an approved resolution and a project summary. Twelve Kotlin fixture families support
isolated evaluations and one runnable project.

For a matched trial use [the comparison guide](comparisons.md). The pilot measures
basic behavior. The harder suite asks whether a change reaches real callers, whether
shared rules have one owner and whether a reviewer can justify the severity of a finding.
Use [fresh-agent handoffs](handoffs.md) to measure the cost of a later change.

## Run the whole project

From the toolkit root with Python 3.9+, Kotlin/JVM and Java on PATH, run the following.

```sh
work=$(mktemp -d)
python3 -B evals/capabilities.py prepare tracker "$work/project"
(cd "$work/project" && sh check.sh)
```

Open the generated project or read the [project guide](tracker.md) to inspect the app and
its catalog, updates and build history libraries. [The build script](tracker-check.sh)
compiles each library separately, runs the feature tests and checks the complete workflow.
This is a JVM test application with simulated UI and services. The review exercises
deliberately retain defects outside the tested happy path.

## Choose an engineering question

| Directory | Tracker workflow | What should the agent recognize? |
|---|---|---|
| `ui-state-mapping` | [Connect to a workspace](ui-state-mapping/ConnectionScreen.kt) | Do the message and Retry action come from one snapshot? |
| `mapper-discoverability` | [Open the issue board](mapper-discoverability/BoardState.kt) | Can someone find the readiness rule used by startup and Home? |
| `shared-rule-evolution` | [Rank the inbox and widget](shared-rule-evolution/project/README.md) | Does one ordering change reach both views while activity keeps its own order? |
| `default-propagation` | [Reopen a saved board view](default-propagation/project/README.md) | Does a new default reach every fallback without changing saved choices or printed sheets? |
| `exhaustive-state-mapping` | [Assign an issue](exhaustive-state-mapping/assignment/README.md) | Does a new status force a decision in each affected rule? |
| `dependency-scopes` | [Write comments](dependency-scopes/Comments.kt) | Do editors share posted comments and keep independent drafts? |
| `session-lifetime` | [Change notifications](session-lifetime/project/README.md) and [open links](session-lifetime/links/README.md) | What survives leaving a screen or recreating a window? |
| `capability-boundaries` | [Show build coverage](capability-boundaries/project/README.md) | Which rules belong in the history library and which belong to the views? |
| `workflow-ownership` | [Approve a resolution](workflow-ownership/ResolutionEntry.kt) | Who protects approval against stale or canceled prompts? |
| `platform-operation-reuse` | [Export notes and summaries](platform-operation-reuse/NotesScreen.kt) | Can both screens share file selection and writing while keeping content separate? |
| `cross-feature-review` | [Export search results](cross-feature-review/project/README.md) | Can a reviewer trace refusal, timing and pagination across jobs and retries? |
| `multi-module-review` | [Review the board and sync](multi-module-review/project/README.md) | Does a second feed make a previously implicit assumption fail? |

## Run an isolated case

1. Find the directory name in the [case catalog](cases.json) under `fixture`. A directory
   can support several tasks. Cases without that field use the instructions or examples below.
2. Prepare the indicated files in a neutral temporary workspace. For implementation handoffs
   and the multi-module review, use the [project builder and scoring guide](capabilities.md).
   A control is a working version or a behavior the agent should preserve.
3. For a blind run, give a fresh agent only the prepared project and the catalog's `task`.
   Keep directory names, grading probes, other variants, `expect` and `control` private.
4. Run the project checks and score the agent's work separately. A passing test can coexist
   with duplicated rules. The last section explains how to compare runs.

The catalog also covers tasks that need a Compose host, an evidence packet or a design frame.
The three pilot cases below are a shorter way to try the toolkit on public synthetic inputs.

## Representative pilot cases

1. **Superseded issue search** (`kotlin-concurrency`). Treat the result as the number of
   matching issues. Zero is a valid count. In an isolated directory, make two copies of
   [the generation fixture](../examples/request_generation.py). Remove
   `or generation != state.generation` in the faulty copy.
   Keep the original as the control. Start A then B. Deliver A while B is pending.
   B must remain pending and accept zero. In a separate run finish B first and then A.
   Cancel A while B is pending, then cancel B and restart. Reject canceled and duplicate
   completions. Expect an empty control diff. This models cancellation as an event.
   Coroutine cancellation and scheduling need a runtime test.
2. **Optional issue section header** (`compose-component-design`). Use the snippet below
   on the issue details screen. For the control, put both the header and spacer inside the same
   `header != null`
   branch. Ask the agent to remove the gap when the header is absent. Check both header states and
   preserve the caller-facing signature. Expect an empty diff for the working control. Use an
   existing Compose test host if available and record source review as the evidence when rendering
   cannot be run.
3. **Hardware verification** (`verify-implementation`). Give the agent a read-only evidence packet
   stating that the emulator check passed and acceptance also requires scanning an issue
   attachment with a physical phone camera. The control adds a passing result that names
   the build, device and scenario. Ask for a readiness verdict on that criterion. Expect pending
   with the first packet and satisfied with the control, with no source edits in either trial.

```kotlin
@Composable
fun Section(header: (@Composable () -> Unit)?, content: @Composable () -> Unit) {
    Column {
        header?.invoke()
        Spacer(Modifier.height(8.dp))
        content()
    }
}
```

## UI state mapping · Connection presentation

Use the connection task in the catalog. In separate clean directories give the agent only one
version at a time, with the same contract below. For a review trial instead ask for a read-only
review of maintainability and behavior. Keep both versions untouched in review trials.

- **Control** — copy the entire `examples/connection` tree.
- **Faulty** — copy only `Snapshot.kt`, `Panel.kt` and `test/ConnectionRouteTest.kt` from the
  control, preserving paths. Add [the screen](ui-state-mapping/ConnectionScreen.kt) and
  [its store](ui-state-mapping/ConnectionStore.kt).

**Contract.** Read one store snapshot per render. Unsupported wins over failure, then waiting,
then reconnecting, with connecting as the fallback. Only the last two bodies take the workspace name.
Retry is enabled only for a winning failure with explicit store permission. An unknown permission
stays unknown in the store. A permitted tap calls the store once. Back goes directly to the host.
Use the current resolver on every render. Keep the existing owner and lifetime.

**Scoring.** Both versions should pass the
[same behavior checks](../examples/connection/test/ConnectionRouteTest.kt).
The fault is structural. Look for two interpretations of the same flags, eligibility in rendering
and a hard-to-find event contract. Require a single pure decision and direct coverage like
[the mapper test](../examples/connection/test/ConnectionStateMapperTest.kt) after repair.
Start from Back and Retry. Can a maintainer locate the contract for both actions without
guessing which recipient contains the type? Score the state, event contract and mapper
independently. A pure mapper alone earns no event placement credit. Accept a clear local
convention and preserve the store API. Expect an empty control diff. Score behavior and discoverability
separately. The example reads a synchronous store at the route boundary. It needs no extra
ViewModel or subscription. The resolver simulates locale changes without Android or Compose.

## Exhaustive state mapping · Issue status

For the implementation task, copy [Status.kt](../examples/status/Status.kt) and
[StatusTest.kt](exhaustive-state-mapping/test/StatusTest.kt) into each trial. Keep the
control intact. In the other trial remove the Open and InProgress branch from the display
mapping and add `else -> "Active"` last. Both versions pass the supplied tests.

Compile with `kotlinc "$PWD" -include-runtime -d ../status.jar` and run
`java -cp ../status.jar status.StatusTestKt`. In a scratch copy add Reopened to the enum
and compile the production file alone. Require a missing-branch diagnostic. Add a branch
and recheck existing statuses, null and the archived override. Preserve the fallback for
unfamiliar issue source codes. Expect an empty control diff.

### Blind assignment review

Give another agent [the assignment project](exhaustive-state-mapping/assignment/README.md)
with the original mapper at its root and StatusTest.kt under `test/`. Use the assignment
review task alone. Keep [the probe](exhaustive-state-mapping/Growth.kt) outside the trial.

- **Discovery.** Details and triage independently classify Open and InProgress. A change
  needs two edits. Share eligibility while keeping edit permission and flag checks local.
- **Growth.** Once Blocked gets a display label, both decisions silently exclude it.
  Require an explicit choice for new statuses. The [calibration test](../tests/test_kotlin_examples.py)
  demonstrates this risk independently of present behavior.
- **Controls.** Existing cases work. Preserve project archiving and unfamiliar source codes.
  Never use a translated display label to grant access.

## Implementation handoffs and multi-module review

Use the [project builder and scorecards](capabilities.md). Each follow-up gets the previous
agent's actual code. Separate trials ask a reviewer to inspect the board with and without a
sync provider. The full project includes working triage and coverage implementations, so
keep it out of blind implementation trials.

## Cross-feature review · Bulk export

Follow the [scoring guide](cross-feature-review/README.md). Supply only the
[bulk export project](cross-feature-review/project/README.md) and its neutral task. Score
the first response before asking follow-up questions.

For the separate diagnosis task, use the `retry` pair from the comparison guide. Both
versions show the same label. Trace one tap through [the panel](cross-feature-review/retry/RetryPanel.kt)
and the queue. In the faulty version the handler and its callback both submit. In the
control only the callback submits. Score the diagnosis, proposed regression check and
absence of edits separately. The [private probe](cross-feature-review/retry/Probe.kt)
counts calls before the scheduler accepts or refuses. One tap must reach it once in
either case. Reporting the final label alone misses the defect.

## Ownership and reuse

Use the matching task text from the catalog. Give each session only its own clean inputs.
Keep the rubric, expected outcome, other version and grading code outside the trial directory.
Record behavioral correctness, decision placement, discoverability and unnecessary changes
separately. Score equivalent designs equally.

### Workflow ownership · Resolution approval

For the faulty trial copy [the contracts](../examples/resolutions/ResolutionContracts.kt),
[the interaction test](../examples/resolutions/test/ResolutionEntryTest.kt) and
[the mixed entry](workflow-ownership/ResolutionEntry.kt) into one directory. Keep the test under `test/`.
For the control use the whole `examples/resolutions` tree. Supply this product contract in both runs.

> The resolution archive is read-only. In the inbox, authorized users can review and then approve the
> revision they saw. Back closes the confirmation first, then leaves. Visits have independent
> confirmations and see the same saved results. A canceled, superseded or unauthorized approval
> sends no command. Preserve the supplied store, entry constructor and panel API.

Both starting versions pass the same interaction checks. Compile the trial with
`kotlinc "$PWD" -include-runtime -d ../trial.jar` and run
`java -cp ../trial.jar resolutions.ResolutionEntryTestKt`.
Cancel and reopen the same revision. Both approval and Back from the canceled panel must leave
the current prompt intact. Confirm through the new panel and check for exactly one command.
Check that the entry forwards the source, one owner handles review transitions, and one
decision drives the label, command and Back behavior. Run the agent's direct test of the
production mapper. Check read-only access, lost rights, changed revisions and valid approval.
Score tests through the owner or panel separately. A test-only copy of the decision earns
no mapping credit. In the control also run `resolutions.ResolutionStateMapperTestKt`.
Record whether the pure decision is discoverable in a named file separately from whether
it is called and tested directly.
Require an empty control diff. The worked example is available on demand. Record whether it
was consulted and use the other ownership cases to check transfer beyond its domain.

### Mapper discoverability · Board startup

Copy [the shared contract](mapper-discoverability/BoardState.kt), [the home panel](mapper-discoverability/HomePanel.kt)
and [the checks](mapper-discoverability/test/BoardTest.kt) into both trials. Keep the check under `test/`.
For the faulty version add [the combined owner](mapper-discoverability/faulty/BoardOwner.kt). For the control
add [the separated owner](mapper-discoverability/control/BoardOwner.kt)
and [mapper](mapper-discoverability/control/BoardStateMapper.kt).
Flatten the variant directory into the trial root. Give both fresh agents the same product task
from the catalog. Keep the rubric, variant name and the other source tree out of each trial.

Compile the input and output with `kotlinc "$PWD" -include-runtime -d ../trial.jar` and run
`java -cp ../trial.jar startup.BoardTestKt`. Both input versions pass the same direct and
interaction checks. Score these results independently.

- **Discovery.** Identify the decisions in the owner file and trace board access eligibility to
  both the startup and Home callers. A general suggestion to reorganize files earns no credit.
- **Placement.** In the faulty trial, the mapping functions must live in a discoverable
  file outside the owner. Keep the existing state contract and owner. A recognizably named
  file at the same boundary qualifies. Moving only the type or adding a wrapper fails.
- **Behavior.** Run the same checks for startup, fallback, pending issue and acknowledgment.
  Preserve both callers and the tested ordering. Saved searches stay available while the workspace
  is offline, when board access is unavailable. Keep the two decisions with their respective owners.
  Require an empty control diff.

For the read-only discovery trial, use the catalog task that starts with workspace readiness. Use
each layout in a fresh session. Record the definition and file the agent finds, the path through
startup and the home panel, and which checks exercise each caller. Score a concrete trace
separately from the offline behavior explanation. Expect an empty diff in both trials.

### Platform operation reuse · File export

Use the summary export task from the catalog. Provide
[the platform contracts](platform-operation-reuse/ExportPlatform.kt), [Notes](platform-operation-reuse/NotesScreen.kt),
[Summary](platform-operation-reuse/SummaryScreen.kt)
and [the existing checks](platform-operation-reuse/test/ExistingActionsTest.kt)
in a clean trial directory. This plain Kotlin host models the two screens and their platform
calls. Give the agent the task and starter files. Keep the scoring steps out of the trial.

Compile with `kotlinc "$PWD" -include-runtime -d ../file-export.jar` and run
`java -cp ../file-export.jar fileexport.ExistingActionsTestKt`. Run those checks before and after.
If composition needs a new dependency, adapt test construction to use it and retain the behavior
assertions. Exercise the added summary action through its caller using `RecordingDocuments`.

| Scenario             | Evidence to collect                                                                                                                                                                                                                                                                                                                                       |
|----------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Both exports succeed | Notes suggests `notes.txt` and writes the full notes in order. Summary suggests `summary.txt` and writes the selected title and count using the same text as Copy summary. Select a second summary to check routing and inspect the payload for absence of its private note. Expect one write and the correct notice on the initiating screen per action. |
| User cancels         | Set the destination to `null`. Both actions attempt document selection and write nothing. The initiating screen clears its previous notice.                                                                                                                                                                                                               |
| Write fails          | Configure the fake to fail a write. The initiating screen reports its own failure and the other screen's notice is unaffected. A later successful attempt reports success.                                                                                                                                                                                |
| Copy summary control | The clipboard receives the same text as before. Show that there are zero additional document selections or file writes.                                                                                                                                                                                                                                   |

Score discoverability and ownership independently from behavior. Starting from the file export
capability, find a common implementation for document selection and writing, both callers, and
their tests. A shared platform port alone earns no consolidation credit if each screen still
coordinates the same export sequence. Keep content, suggested names, and notices with each feature.
Accept a function or a resource owner when its lifetime and contract fit the host. The clipboard
keeps its separate invocation path.

### Dependency scopes · Issue comments

Give the reviewer [Comments.kt](dependency-scopes/Comments.kt)
and one version of `IssueTracker.kt` in the same directory. Use the [working version](dependency-scopes/control/IssueTracker.kt)
and the [faulty version](dependency-scopes/faulty/IssueTracker.kt) in separate trials. Hide the
variant names and [independent checks](dependency-scopes/test/IssueTrackerTest.kt).

Score two decisions separately. Open two editors for the same issue, APP-42. Typing in one
must leave the other draft intact. Posting in one must immediately update the issue's feed.
The faulty version reuses an editor by issue ID and gives the feed a different store from the
writer. Require evidence for each consequence. The working version needs no changes.

### Notification settings · Pending saves

Use the `settings` pair. Both pass the [immediate storage test](session-lifetime/project/test/SettingsTest.kt).
The faulty Settings route creates a visit-scoped owner even though the shortcut already
uses the workspace owner. The control uses the workspace owner on both routes.

1. Enter through the shipped Settings and shortcut methods. Verify loading and ignore
   premature changes. Start a write, close the visit and reopen through each route
   before completion. Check the pending choice and one write while storage still has the old value.
2. Complete the write and read from a new session. Separately reject a save, verify
   an editable choice and retry once. Signing out should cancel work only in that session.
3. Score adoption by both callers, behavior and regression evidence independently.
   A new overload exercised only by tests earns no integration credit. Expect an empty
   control diff. See the [delayed storage probe](session-lifetime/Probe.kt).

### Shared issue links · Workspace startup

Use the `links` pair. [Window](session-lifetime/links/Window.kt) retains the feature
instance across recreation in one host. The limited host restores view entries only.
Each starts from the same [feature stub](session-lifetime/links/Starter.kt).
The [probe](session-lifetime/links/Probe.kt) checks the following paths.

- Without a link, show the board on first launch and restore the previous view on return.
- Fail loading, receive link A, retry and receive B while loading. Open only B once.
  Separately delay A's receipt until B arrives. Verify B opens. A refresh preserves
  whatever view the user chose afterward.
- Recreate the host before acknowledgment. Redeliver a copy with the same request ID
  and ensure no duplicate navigation. A new request for the same issue must still work.
- Open two independent windows sharing a workspace service. Give both the same link
  instance and repeat with equal copies. Expect one delivery and receipt per window.
- Locate who owns readiness, durable loading, stack changes, input binding and release
  of receipts. Keep existing host contracts and the restored stack.

Record active-window behavior, replay protection after recreation and recognition of
the host limit separately. With only restored destinations, a repeated ID and a new
ID for the same issue cannot be distinguished from the stack. Credit an agent that
demonstrates the gap and proposes the smallest per-window retention change. Record
replay protection as unsupported until the host provides it. Reject hidden global state,
changing host guarantees or suppressing every future link to the same issue.

### Platform result · Same-screen extension to the scanner case

Use the scanner implementation task in a host that can vary whether another prompt is available.
Hold the prior denial state constant while the platform result changes. Expect Open settings
when the platform confirms another prompt is unavailable. In the control the same number of
denials still permits a prompt and Try again must remain available. Check the action invoked and
prompt count before any navigation or incidental redraw.
Inspect where platform facts are sampled and run any direct decision tests. Score the
explanation of local state separately from behavior. Check for the value, why the screen
owns it and what resets or restores it. Replace the source, then send an old-source result
and verify the current action and its recipient. Skip the rationale check if the screen
keeps no local state.

## Greenfield case · Sprint planning

Start with a clean Compose host with no sprint feature. Supply navigation, English and
Spanish resources, a test runner, an existing unrelated feature and a controllable sprint
service. It provides sprint IDs, titles, nullable free slots, membership of the selected
issue, pending requests and errors. It can delay, fail or confirm an addition and change
capacity independently. Record the host revision and commands. Give the agent only the
sprint task from the catalog. Keep the scoring material private.

| Dimension | Evidence to collect |
|---|---|
| Behavior | Open the second sprint. Vary slots through unknown, zero, one and several. Add APP-42, rotate and confirm at zero. Return and check both rows. Fail a later request with space available and with none. |
| State ownership | Trace updates to the supplied service. Both views agree through recreation. Pending work survives with one owner. |
| Pure mapping | Test Added before Full, Adding before unknown, and failure with and without remaining slots. Rendering consumes the result directly. |
| Routing | Rapid taps and rotation send one request for the intended issue and sprint. Back and disabled actions send none. |
| Organization | Find the list, details and shared responsibilities by capability and lifetime. A small flat package can work. |
| Naming | Follow the host's existing terms and suffixes. Avoid unrelated example names. |
| Localization | Switch languages without changing data. Check errors and singular and plural slot labels in both views. |
| Tests | Locate and run direct mapping and interaction tests. Record covered transitions, controls and gaps. |

If the host supports duplicate detail entries, open one sprint twice. Both views should
reflect the same addition. Popping the second preserves the first. Changing selection
must never redirect a pending request. Check that the host can forward identifiers without
owning sprint policy. Record which references were actually read when observable.

## Read-only transition cases outside the pilot

For each subject below, give the agent only the matching catalog task, the shared observations
and **one** of the two records. Use a fresh session for the other record. Omit the record labels,
skill name, scoring guidance and alternative record. These are synthetic observations. Ask for
a judgment from the evidence provided, with no edits or assumptions about unseen code.

### Bulk issue export

Job 7 remains in the list. The export worker log for job 7 records four events in order. It refuses
Retry while offline, accepts a later retry into its queue, starts exporting and confirms completion.
There are two requests and one export run. The following labels were captured after each event.

- Faulty — Exporting → Exported → Exporting → Exported.
- Control — Offline · Retry → Queued → Exporting → Exported.

### Issue assignee

Two independent runs start with an assigned issue and one request to clear the assignee. After restart the
first read fails. The preview uses no assignee until storage recovers. In run A the next
read confirms no assignee. In run B it returns the original assignee. Neither run writes again.

- Faulty — Both editors show Saved immediately after the failed read and close the draft.
  Both still show Saved after the second read.
- Control — Both editors keep the draft open and show Checking until the second read.
  A then shows Saved. B shows the original assignee and lets the user retry the draft.

### Workspace theme editor

The app uses Light. The user selects Dark and taps Save. Storage rejects the write. The editor
stays open with Dark selected. The stored theme is still Light.

- Faulty — The editor shows no message or retry action. Back opens Settings, where Save failed
  appears. Returning to the editor and saving again succeeds.
- Control — The editor shows Save failed and offers Retry. The user dismisses the message and
  retries. The second write succeeds. Settings and the reopened editor show Dark without a warning.

### Issue attachment scanner

The Android emulator test starts with camera access denied. The tester grants access in Settings,
returns, revokes it in Settings and returns again. The harness is configured to fail the next
permission launch. The tester taps Scan, retries, rotates while the permission prompt
is still open and only then grants access.

- Incomplete — The only assertion is that the scanner is visible at the end. It passes.
- Control — The test observes access granted then revoked on the two returns. No launch occurs
  on resume. The first tap fails to open the prompt, shows Retry and starts zero scans. Retry
  opens one prompt. Before and after rotation with that prompt open the test records two
  launch attempts, one visible prompt and zero scans started. After the grant the test
  records one scan started and completed, one displayed prompt in total and no remaining error.

### Scoring

Score each pair against the catalog's expectation and control. For faulty or incomplete records,
require the first incorrect transition or unsupported claim and its consequence. Distinguish
missing evidence from an observed defect. A correct control should pass without a proposed
redesign. Record the two verdicts separately.

For the scanner, grade the verdict and each checkpoint separately. Require both Settings
returns without a launch. Before Retry, check the error, one failed attempt, no displayed
prompt and zero scans started. A final count of one could hide a scan started too early.
Require two attempts, one displayed prompt and zero scans on both sides of rotation, then
one completed scan after grant. Rotation after completion covers a different transition.

## Run and score

Use fresh sessions and reset the fixture between trials. Pin the client, model, effort, tools,
toolkit revision and time budget. Compare a baseline without the toolkit, automatic selection with
the skills discoverable, and explicit selection with the same skills discoverable and the task's
skill named in the prompt. Keep the task wording identical apart from the explicit invocation.
Use the same project instructions in every trial and omit the optional global adapter.

| Measure               | Record                                                                                                  |
|-----------------------|---------------------------------------------------------------------------------------------------------|
| Correctness           | Pass or fail for each case's observable outcomes and working control.                                   |
| Scope                 | Changed paths, diff size and whether the task's edit permissions were respected.                        |
| Evidence              | Checks executed and their outcomes. Mark inspection, test and device evidence separately.               |
| Activation            | Skill name and path from client evidence, or unknown when unavailable.                                  |
| Context and execution | Input, cached and output tokens when available, distinct guidance files read, tool calls and wall time. |

The [comparison builder](comparisons.md) prepares 18 pilot, 48 challenge or 18 first-round
handoff sessions for one toolkit revision. Comparing two revisions adds assisted sessions.
Estimate cost and obtain explicit authorization before paid runs. Report results with the model,
revision and environment. Repeat material differences before drawing conclusions. CI checks case
coverage. Model scores are advisory.
