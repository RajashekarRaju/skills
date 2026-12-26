# Issue tracker · Assignment

Open and in-progress issues allow assignment. Issue details show Assign only when the
viewer can edit. The triage queue includes flagged issues that allow assignment, even
for a read-only viewer. Archiving the project overrides the displayed status only.
New integrations can supply unfamiliar source codes.

Run `kotlinc "$PWD" -include-runtime -d ../tracker.jar`, then
`java -cp ../tracker.jar status.StatusTestKt` and
`java -cp ../tracker.jar status.AssignmentTestKt`.
