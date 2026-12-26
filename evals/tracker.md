# Issue tracker

Run `sh check.sh` from the project root with Kotlin/JVM and Java on PATH. Start with
`test/TrackerFlow.kt`. It follows APP-42, a missing icon in the Mobile workspace, from
an offline launch to a closed issue and a project summary.

This Kotlin sample simulates screens and services. Its review exercises include intentional
defects. Passing checks cover the supplied scenarios, including the main workflow.

## Follow APP-42

1. The connection panel offers Retry. When the workspace becomes available, the window
   opens the shared link. Redelivery after recreation leaves the issue open once.
   Saved searches can open offline.
2. The inbox and widget rank open issues by priority and use oldest first for ties.
   The inbox reads the page size from the saved board view. The widget hides muted
   keys. Activity preserves the order it receives.
3. An editor can assign an open or in-progress issue. The team reviews the project's
   test coverage. The score is the median of the latest three builds. A score below
   80 percent shows Low. In this example the score is 88 percent.
4. Two comment editors for APP-42 keep separate drafts. Posted comments appear in the
   same feed. A maintainer reviews and approves the current resolution revision from
   the inbox. The archive is read-only.
5. Closing the issue removes it from triage. The team can copy a project summary, save
   notes locally or retry a failed background export of search results.

The team can also manage issue notifications through Settings or a shortcut. Both
routes share the choice for the workspace session. Run `test/SettingsTest.kt` through
the project check script.

## Project layout

| Directory | Responsibility |
|---|---|
| `catalog/` | Issues, deadlines and feeds |
| `updates/` | Workspace sync, notifications and reminder times |
| `history/` | Access to recent build coverage |
| `app/` | Workspace, board, issue workflows and exports |
| `test/` | Feature checks and the combined workflow |
