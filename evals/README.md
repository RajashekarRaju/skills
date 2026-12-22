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

One pass is 18 sessions across the three cases, two fixture states and three modes. Estimate cost
and obtain explicit authorization before paid runs. Report per-case results with the model,
revision and environment. Repeat material differences before drawing conclusions. CI checks case
coverage. Model scores are advisory.
