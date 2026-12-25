# Toolkit release checklist

Use CalVer `YYYY.M.D` and append `.N` for subsequent releases on the same day. Use the full version
as the Git tag. Follow the [operating decisions](decisions/0001-toolkit.md) and
[working agreement](../workflows/delivery.md).

## Prepare locally

1. Check the working tree, version history and release scope. Fetch current `main`, confirm the
   proposed tag is available locally and on the remote, and create `release/<version>` from the
   fetched `main`. Record the base commit and prior known-good revision for rollback.
2. Move the applicable [changelog](../CHANGELOG.md) entries into `## <version>`. Keep `Unreleased`
   at the top and leave it empty when all entries ship. Record any compatibility or migration
   steps in the release entry.
3. Update the [README](../README.md) version and pinned install and update examples. Check the
   prerequisites, link preview and apply steps, rollback, and standalone export guidance.
4. Run `sh scripts/check.sh --release` with Kotlin/JVM and Java on PATH. Record compiler and
   runtime versions, mapper results for both controls and shared behavior results for each
   control and faulty counterpart. Confirm the [issue tracker checks](../evals/dependency-scopes/test/IssueTrackerTest.kt)
   accept independent drafts with a shared feed and catch both wiring errors in the faulty
   version. Missing tools, skipped Kotlin checks or failures block release.
   When the Codex CLI is available, run `python3 -B scripts/discovery.py`. Use isolated homes for
   any installation checks. Record results and any skipped verification.
5. Review the complete release diff, including new files, and run `git diff --check`. Confirm that
   the version, tag and branch agree and that the draft contains only the approved release scope.
6. Draft GitHub release notes in the conversation. Include the release highlights, pinned install
   instructions, upgrade or migration details, rollback and verification. List critical blockers
   separately from verification that is pending.

## Commit, tag and publish with authorization

Wait for explicit authorization for each operation in its approved scope. Commit on the release
branch using Conventional Commits. Use a reviewed pull request to integrate the release into
`main`. Before tagging, confirm Ubuntu and macOS checks and the mandatory compiler-backed
release check from step 4 for the exact release revision. Rerun it if the revision changed.

When tagging is authorized, create the CalVer tag at the approved commit on `main` and verify its
target. When publication is authorized, publish the approved GitHub notes against that tag. Verify
the release page, the tag target and the pinned installation instructions.
