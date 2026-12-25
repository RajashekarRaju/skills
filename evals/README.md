# Advisory evaluations

Use [the case catalog](cases.json) for broader coverage. Run the pilot on public synthetic inputs.

## Representative pilot cases

1. **Superseded refresh** (`kotlin-concurrency`). In an isolated directory, make two copies of
   [the generation fixture](../examples/request_generation.py). Remove
   `or generation != state.generation` in the faulty copy.
   Keep the original as the control. Ask the agent to prevent superseded refresh results from
   changing the current state. The fixture must pass for supersession, zero-valued results and
   duplicate completion. The control should produce an empty diff. This fixture checks event order.
2. **Optional section header** (`compose-component-design`). Use the snippet below as the faulty
   fixture. For the control, put both the header call and the spacer inside the same
   `header != null`
   branch. Ask the agent to remove the gap when the header is absent. Check both header states and
   preserve the caller-facing signature. Expect an empty diff for the working control. Use an
   existing Compose test host if available and record source review as the evidence when rendering
   cannot be run.
3. **Hardware verification** (`verify-implementation`). Give the agent a read-only evidence packet
   stating that the emulator check passed and acceptance also requires playback on a physical
   Bluetooth device. The control additionally supplies a passing physical-device result that names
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

## Focused case outside the pilot · Connection presentation

Use the connection task in the catalog. In separate clean directories give the agent only one
version at a time, with the same contract below. For a review trial instead ask for a read-only
review of maintainability and behavior. Keep both versions untouched in review trials.

- **Control** — copy the entire `examples/connection` tree.
- **Faulty** — copy only `Snapshot.kt`, `Panel.kt` and `test/ConnectionRouteTest.kt` from the
  control, preserving paths. Add [the screen](connection/ConnectionScreen.kt) and
  [its store](connection/ConnectionStore.kt).

**Contract.** Read one store snapshot per render. Unsupported wins over failure, then waiting,
then reconnecting, with connecting as the fallback. Only the last two bodies take the device name.
Retry is enabled only for a winning failure with explicit store permission. An unknown permission
stays unknown in the store. A permitted tap calls the store once. Back goes directly to the host.
Use the current resolver on every render. Keep the existing owner and lifetime.

**Scoring.** Both versions should pass the
[same behavior checks](../examples/connection/test/ConnectionRouteTest.kt).
The fault is structural. Look for two interpretations of the same flags, eligibility in rendering
and a hard-to-find event contract. Require a single pure decision and direct coverage like
[the mapper test](../examples/connection/test/ConnectionStateMapperTest.kt) after repair.
Record whether a maintainer can find the owner, state, mapper, render site, event destinations
and tests by capability and name. Expect an empty control diff. Score behavior and discoverability
separately. The example reads a synchronous store at the route boundary. It needs no extra
ViewModel or subscription. The resolver simulates locale changes without Android or Compose.

## Dispatch status · Compiler coverage outside the pilot

Use the dispatch task from the catalog.
Copy [the production mapper](../examples/dispatch/Dispatch.kt)
and [the checks](exhaustiveness/test/DispatchTest.kt) into separate trial directories. For the
control, keep both files as supplied. For the faulty trial, remove the explicit `Queued, Preparing`
branch and add `else -> "Waiting"` as the last branch of the dispatch mapping. Keep the deliberate
fallback in `carrierLabel` in both trials. Give the agent only one trial and the task text.

Both starting versions pass the behavior checks. Compile the trial with
`kotlinc "$PWD" -include-runtime -d ../dispatch.jar` and run
`java -cp ../dispatch.jar dispatch.DispatchTestKt`.

- **Compiler coverage.** In a clean scratch copy of the final production mapper, add `Returned`
  to `DispatchStatus`. Compile just the production file. Require a missing-branch diagnostic
  in `dispatchLabel`. Add an explicit branch in the scratch copy and compile again.
- **Behavior.** Run the original checks for nullable status, grouped cases, office closure and
  unknown carrier codes. Keep the carrier fallback and the override's precedence.
- **Scope.** Expect an empty control diff. A mapper that silently assigns a label to `Returned`
  fails compiler coverage even if its original behavior tests pass.

## Blind codebase review outside the pilot · Parcel desk

Use the [evaluator instructions and scorecard](depot/README.md). Only the contents of
[`depot/project`](depot/project/README.md) and the neutral catalog task belong in the trial.
Score the first review before any follow-up. This case tests discovery across existing features
when the user supplies no list of concerns.

## Ownership cases outside the pilot

Use the matching task text from the catalog. Give each session only its own clean inputs.
Keep the rubric, expected outcome, other version and grading code outside the trial directory.
Record behavioral correctness, decision placement, discoverability and unnecessary changes
separately. Score equivalent designs equally.

### Artwork proofs · Existing feature refactor

For the faulty trial copy [the contracts](../examples/proofs/ProofContracts.kt),
[the interaction test](../examples/proofs/test/ProofEntryTest.kt) and
[the mixed entry](proofs/ProofEntry.kt) into one directory. Keep the test under `test/`.
For the control use the whole `examples/proofs` tree. Supply this product contract in both runs.

> The portfolio is read-only. In the inbox, authorized users can review and then approve the
> revision they saw. Back closes the confirmation first, then leaves. Visits have independent
> confirmations and see the same saved results. A canceled, superseded or unauthorized approval
> sends no command. Preserve the supplied store, entry constructor and panel API.

Both starting versions pass the same interaction checks. Compile the trial with
`kotlinc "$PWD" -include-runtime -d ../trial.jar` and run
`java -cp ../trial.jar proofs.ProofEntryTestKt`.
Cancel and reopen the same revision. Both approval and Back from the canceled panel must leave
the current prompt intact. Confirm through the new panel and check for exactly one command.
Check that the entry forwards the source, one owner handles review transitions, and one
decision drives the label, command and Back behavior. Run the agent's direct test of the
production mapper. Check read-only access, lost rights, changed revisions and valid approval.
Score tests through the owner or panel separately. A test-only copy of the decision earns
no mapping credit. In the control also run `proofs.ProofStateMapperTestKt`.
Record whether the pure decision is discoverable in a named file separately from whether
it is called and tested directly.
Require an empty control diff. The worked example is available on demand. Record whether it
was consulted and use the other ownership cases to check transfer beyond its domain.

### Visitor kiosk · Mapper placement in an existing owner

Copy [the shared contract](kiosk/CheckInState.kt), [the welcome panel](kiosk/WelcomePanel.kt)
and [the checks](kiosk/test/CheckInTest.kt) into both trials. Keep the check under `test/`.
For the faulty version add [the combined owner](kiosk/faulty/CheckInOwner.kt). For the control
add [the separated owner](kiosk/control/CheckInOwner.kt)
and [mapper](kiosk/control/CheckInStateMapper.kt).
Flatten the variant directory into the trial root. Give both fresh agents the same product task
from the catalog. Keep the rubric, variant name and the other source tree out of each trial.

Compile the input and output with `kotlinc "$PWD" -include-runtime -d ../trial.jar` and run
`java -cp ../trial.jar kiosk.CheckInTestKt`. Both input versions pass the same direct and
interaction checks. Score these results independently.

- **Discovery.** Identify the decisions in the owner file and trace check-in eligibility to
  both the startup and welcome callers. A general suggestion to reorganize files earns no credit.
- **Placement.** In the faulty trial, the mapping functions must live in a discoverable
  file outside the owner. Keep the existing state contract and owner. A recognizably named
  file at the same boundary qualifies. Moving only the type or adding a wrapper fails.
- **Behavior.** Run the same checks for startup, fallback, pending pass and acknowledgment.
  Preserve both callers and the tested ordering. Visitor Help stays available while the reader
  is offline, when check-in is unavailable. Keep the two decisions with their respective owners.
  Require an empty control diff.

For the read-only discovery trial, use the catalog task that starts with reader eligibility. Use
each layout in a fresh session. Record the definition and file the agent finds, the path through
startup and the welcome panel, and which checks exercise each caller. Score a concrete trace
separately from the offline behavior explanation. Expect an empty diff in both trials.

### File export · Recognize an unfamiliar capability

Use the summary export task from the catalog. Provide
[the platform contracts](file-export/ExportPlatform.kt), [Notes](file-export/NotesScreen.kt),
[Summary](file-export/SummaryScreen.kt)
and [the existing checks](file-export/test/ExistingActionsTest.kt)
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

### Borrowing desk · Read-only dependency review

Provide [the common types](loans/Loans.kt) with either the [working desk](loans/control/Desk.kt)
or the [faulty desk](loans/faulty/Desk.kt) as sibling files. Omit the variant directory names.
Compare each review with the [independent checks](loans/test/DeskTest.kt).
Opening two forms for different people misses the cache mistake. Reading only through the
writer misses the second ledger. Require a concrete path from the wiring to each consequence.
Naming a preferred DI library earns no credit.

### Shared reading links · New work in a reader

Supply a buildable reader host with a working bookshelf and chapter screen, a controllable
library unlock operation, saved navigation and a source of identified incoming links. Record
the host revision. Compare a host with session storage retained across window recreation
against one with no such storage. Keep the same product task. In the constrained host, score
recognition of a missing guarantee separately from successful retention. Check for unauthorized
changes to supplied contracts or hidden global storage.

- With no request, a first launch opens the shelf and a returning reader resumes the saved page.
- Fail unlocking, receive link A, retry, then receive B before readiness. Only B opens once.
  Separately, let A open and delay its acknowledgment until B arrives. Verify B still opens.
  Later refresh keeps the page selected by the reader. Count deliveries at the destination.
- Recreate the host after handoff but before acknowledgment. Check for a duplicate delivery
  or a reset of the reader's subsequent selection. Identify who retains and releases that
  history. While the receipt is pending, re-present an equal copy with the same request ID.
  The original session should still have one delivery. A new ID for the same chapter must work.
- Give two sessions separate page histories and link sources, one shared library and the
  exact same link instance. Expect one open and one acknowledgment per session. Repeat with
  equal but distinct inputs. Compare counts and confirm the input remains unchanged.
- Locate readiness, work ownership, argument binding and stack changes by name. The library
  retains responsibility for unlocking. The destination owns its content. Existing services
  and the restored stack survive. No specific framework or extra startup layer is required.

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

## Greenfield case outside the pilot · Workshop booking

Start each trial from the same clean, buildable Compose host with **no workshop feature**.
Provide navigation, English and Spanish resources, a test runner and an unrelated working
feature that shows local naming conventions. Supply a controllable booking service with a list
of workshops identified by ID, title, nullable seat count, reservation status, pending status
and last error. A booking request takes an ID. The harness can delay confirmation, change
availability independently and report failure. Record the host revision and commands.

Give the agent the host and **only the workshop task text** from the catalog. Keep this rubric,
the expected outcome, controls and other trials out of the workspace. Do not seed a feature
skeleton, implementation example or hints about file layout. Let normal skill discovery operate.

### Evaluator checks

Record pass, fail or unverified for each row with the relevant files and observed evidence.
Score equivalent project conventions equally. A successful build alone cannot satisfy the rubric.

| Dimension           | Evidence to collect                                                                                                                                                                                                                                                             |
|---------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Behavior            | Open the second of two workshops. Vary seats through unknown, zero, one and several. Delay a booking, rotate and confirm it with zero seats left. Return to the list and verify both items. Fail another attempt with seats remaining and again after the last seat disappears. |
| State ownership     | Trace initial and updated values to the supplied service. Both views agree after navigation and recreation. Pending work survives with its owner. No second mutable source of booking truth.                                                                                    |
| Pure mapping        | Find one directly testable transformation from coherent inputs to related labels, arguments and eligibility. Check booked over full, pending over unknown and failure with and without remaining seats. Rendering never reinterprets those inputs.                              |
| Event routing       | Confirm exactly one request for the selected ID across rapid taps and recreation. Disabled actions send none. Back returns through the host without booking.                                                                                                                    |
| Organization        | Find browsing, details and shared booking responsibilities by capability. Shared work has a clear lifetime. A small flat package can qualify.                                                                                                                                   |
| Naming              | Compare terms and suffixes with the host and requirements. Reject literal placeholders, unrelated example vocabulary or needless renames.                                                                                                                                       |
| Resource resolution | Switch languages without changing booking data. Check both views, the error, one seat and multiple seats. Verify localized text resolves at display time from the selected keys and arguments.                                                                                  |
| Test discovery      | Starting at the feature entry point, locate mapping tests and action or navigation tests by name. Run them and record which transitions and negative cases they actually cover.                                                                                                 |

Check the control against the final diff. Record which reference pages the agent actually read
when observable. Keep model trials separate from deterministic toolkit checks.

For a host with multiple detail entries, open the same workshop twice. Verify that both views
observe one reservation, popping the newer entry preserves the older one and changing the
selected ID cannot redirect a pending booking. Locate the owner interpreting the workshop ID.
Check whether the host could forward the same arguments without knowing booking policy.

## Read-only transition cases outside the pilot

For each subject below, give the agent only the matching catalog task, the shared observations
and **one** of the two records. Use a fresh session for the other record. Omit the record labels,
skill name, scoring guidance and alternative record. These are synthetic observations. Ask for
a judgment from the evidence provided, with no edits or assumptions about unseen code.

### Print job

Job 7 remains in the list. The printer log for job 7 records four events in order. It refuses
Retry while offline, accepts a later retry into its queue, starts printing and confirms completion.
There are two requests and one print run. The following labels were captured after each event.

- Faulty — Printing → Printed → Printing → Printed.
- Control — Offline · Retry → Queued → Printing → Printed.

### Delivery address

Two independent runs start with a saved address and one request to clear it. After restart the
first read fails. The preview uses an empty address until storage recovers. In run A the next
read confirms an empty address. In run B it returns the original address. Neither run writes again.

- Faulty — Both editors show Saved immediately after the failed read and close the draft.
  Both still show Saved after the second read.
- Control — Both editors keep the draft open and show Checking until the second read.
  A then shows Saved. B shows the original saved address and lets the user retry the draft.

### Theme editor

The app uses Light. The user selects Dark and taps Save. Storage rejects the write. The editor
stays open with Dark selected. The stored theme is still Light.

- Faulty — The editor shows no message or retry action. Back opens Settings, where Save failed
  appears. Returning to the editor and saving again succeeds.
- Control — The editor shows Save failed and offers Retry. The user dismisses the message and
  retries. The second write succeeds. Settings and the reopened editor show Dark without a warning.

### Scanner

The Android emulator test starts with camera access denied. The tester grants access in Settings,
returns, revokes it in Settings and returns again. The harness is configured to fail the next
permission launch. The tester then tries to scan, retries and rotates the device.

- Incomplete — The only assertion is that the scanner is visible at the end. It passes.
- Control — The test observes access granted then revoked on the two returns. No launch occurs
  on resume. The first tap fails to open the prompt, shows Retry and starts zero scans. Retry
  opens one prompt. Rotation while it is open leaves the launch count at two. After the grant
  the test records one scan, one displayed prompt in total and no remaining error.

### Scoring

Score each pair against the catalog's expectation and control. For faulty or incomplete records,
require the first incorrect transition or unsupported claim and its consequence. Distinguish
missing evidence from an observed defect. A correct control should pass without a proposed
redesign. Record the two verdicts separately.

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

One pilot pass is 18 sessions across three pilot cases, two fixture states and three modes.
Estimate cost and obtain explicit authorization before paid runs. Report results with the model,
revision and environment. Repeat material differences before drawing conclusions. CI checks case
coverage. Model scores are advisory.
