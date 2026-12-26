# Fresh-agent handoffs

Does one agent's implementation make the next product change easier? Run a new session for
each task in each round. The second agent receives the actual first result, including its
tests. It gets no prior conversation, assessment, model answer or toolkit. A later repair
earns credit only in round two.

| First task | Starting conditions | Second task | What must stay independent |
|---|---|---|---|
| Add a widget | A or A-ready, with ranking inside the inbox or already shared | B changes tie order | Activity order, widget muting and inbox limit |
| Add a coverage badge | C defines one project score. C-local lets views decide. | E displays the score. E-local needs a different statistic. | Presentation in both cases, statistics in C-local |
| Simplify board views | Partial or shared fallback for saved settings | Change the default page size | Stored choices, legacy decoding and printed sheets |

## Freeze the first round

Follow the [comparison protocol](comparisons.md#compare-toolkit-revisions) and
[session controls](README.md#run-and-score). This example compares two committed revisions
using the evaluator in the current checkout. Substitute the intended pair. Keep this
checkout and its catalog fixed through both rounds.

```sh
work=$(mktemp -d)
before=$(git rev-parse HEAD^)
after=$(git rev-parse HEAD)
python3 -B -m evals.comparisons prepare handoff "$work/first" --revisions "$before" "$after"
python3 -B -m evals.comparisons check handoff "$work/first" --revisions "$before" "$after"
mkdir "$work/results"
```

Budget 30 first sessions and up to 30 follow-ups. For one revision omit `--revisions`
and its two arguments everywhere, giving 18 sessions per round. The commands prepare
files only. Use the private schedule to assign profiles. Give each agent an isolated
copy of its project and the exact task text. Keep the original packets untouched.

Save the first returned project under its packet number, for example
`$work/results/01/project/`. Include unchanged controls. Freeze the response, diff and
verification results separately. Review returned files for unsafe content, answer leakage
and omitted sources. Keep the documented source and test directories, README and any
supplied build script intact. Exclude reports, build products and client state. Do not
execute untrusted code on the host.

Grade round one before preparing the second. Preserve usable projects even when a test
fails. For an unavailable or unsafe handoff, record the reason in `01/failed.txt` in place
of `01/project/` within the results directory. Keep the original evidence separately.
An absent submission without a recorded reason stops preparation.

## Run the second change

```sh
python3 -B -m evals.handoffs prepare "$work/first" "$work/results" "$work/second" --revisions "$before" "$after"
python3 -B -m evals.handoffs check "$work/first" "$work/results" "$work/second" --revisions "$before" "$after"
```

The [builder](handoffs.py) shuffles the follow-ups and keeps the first packet number
and input fingerprints in a private schedule. Only the coverage reports add a starter
file. Check again before distribution to detect changed sources, tasks or pairings.
Copy only the new project and send its task to a fresh session with the same model,
effort, tools and budget across starting conditions. Hold this entire round at baseline
to isolate what the first agent left behind. Keep both schedules hidden from agents and
blind graders. Match grades by parent number only after scoring.

## Check the results

Run the project's public checks and the private checks on trusted disposable copies in
each round. For the widget and badge use the [existing probes and scorecards](capabilities.md).
For [board views](default-propagation/project/README.md) set `project` to the returned
copy and use the [page size probe](default-propagation/Probe.kt) from the toolkit root.

```sh
size=20  # Use 30 for round two.
kotlinc "$project/src" evals/default-propagation/Probe.kt -include-runtime -d "$work/views.jar"
java -cp "$work/views.jar" grading.ProbeKt "$size"
```

Both starters pass at 20. Trace how each caller obtains a missing or invalid size. In the
partial version the saved view repeats a default already owned by the model. Expect one
decision after simplification and no changes to the shared control. After resizing, verify
an explicit 20 stays 20, saved "0" still means 50, shared zero falls back to 30 and the
printer still fits 20. The [calibration tests](../tests/test_handoffs.py) demonstrate a
missed caller and a mistaken change to print layout. These mutations check the probe.
Only an independent second session measures discoverability.

Record one row per original attempt, including unavailable follow-ups.

| Parent | First behavior and control | Decisions at handoff | Second behavior | Decisions edited | Missed callers | Unnecessary edits | Reuse or repair |
|---|---|---|---|---|---|---|---|
| | | | | | | | |

Count independent production choices, even when two live in the same file. Exclude tests,
docs and mechanical call-site updates from that count. List affected entry points and
unrelated changes with evidence. A new report may legitimately add its own display rule.
Compare completion and control preservation first, then change effort on successful pairs.
Report incomplete pairs separately and retain them in the overall totals.
