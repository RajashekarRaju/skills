# Agentic Engineering Toolkit

A personal engineering toolkit for Kotlin, Android, Jetpack Compose and Material 3. One developer,
one agent and sixteen focused skills. The toolkit lives outside your apps. It adds no runtime
dependency to a consuming project.

**2026.12.22 · Apache 2.0 · Codex first**

[Decisions](docs/decisions/0001-toolkit.md) · [Engineering baseline](docs/decisions/0002-engineering.md) · [Working agreement](workflows/delivery.md) · [Evaluation strategy](evals/README.md)

## Install 2026.12.22

Use Git, Python 3.9+ and a POSIX shell on macOS or Linux. For a fresh install, clone the release tag
into a stable path outside your applications. Then run the local checks and preview the skill links.

```sh
mkdir -p ~/Developer
git clone --branch 2026.12.22 https://github.com/RajashekarRaju/skills.git ~/Developer/skills
cd ~/Developer/skills
sh scripts/check.sh
sh install.sh
```

For a small trial, apply the links for two skills. For the complete collection omit their names.

```sh
sh install.sh kotlin-concurrency review-changes --apply
sh install.sh --apply
```

Restart the coding client and try this read-only request in a familiar project.

> Use $kotlin-concurrency to review cancellation during screen recreation. Trace the owner and
> failure path. Keep correct code intact and report any missing evidence. Do not edit.

The installer creates individual absolute directory links under `~/.agents/skills/`. Read the full
checkout through the real path behind the link. If a client restricts access to parent directories,
use a standalone export instead. Conflicts at the target paths stop the batch. Check other discovery
scopes for overlapping names separately.

### Optional Codex defaults

Review [the adapter](adapters/codex/AGENTS.md) first. For users without global instructions,
`sh install.sh --instructions` previews all skills plus a link to `$CODEX_HOME/AGENTS.md` (default
`~/.codex/AGENTS.md`). Add `--apply` to install. Existing instructions are never merged or
overwritten. If you already have a file, leave it intact and selectively incorporate compatible
preferences yourself. The repository's own AGENTS.md is for toolkit maintenance.

### Update and rollback

Keep one active copy of each skill name in a clean checkout pinned to a reviewed release tag.
Changes in the linked checkout become visible on reload. Keep everyday edits in a separate
development checkout.

From the checkout your skills link to, record the current commit with `git rev-parse HEAD`. Fetch
the chosen release with `git fetch origin tag 2026.12.22`. Review its diff, including scripts and
permission changes, and run the checks in a separate checkout at the candidate tag. Then switch
the linked checkout to the verified tag and check it again.

```sh
git switch --detach refs/tags/2026.12.22
sh scripts/check.sh
sh install.sh
```

Apply any needed link changes for the selected skills, remove retired links and reload the client.
To roll back, use `git switch --detach <previous-commit>` in the same clean checkout. Reconcile
the selected links, rerun the checks and reload the client.

Before moving or deleting this checkout, preview and then remove its links. Include `--instructions`
if installed. Omit names for all links to this checkout.

```sh
sh uninstall.sh --instructions
sh uninstall.sh --instructions --apply
```

Only exact absolute symlinks pointing to this checkout are considered managed, including manually
made identical links. Empty parent directories remain. Uninstallation can remove stale links from
renamed skills. Avoid concurrent installation or profile changes.

### Standalone export

Export outside the checkout into a new directory whose final name matches the skill.

```sh
python3 scripts/toolkit.py export kotlin-concurrency ../dist/kotlin-concurrency
```

The result includes focused references, the agreement, license and attribution. Relevant guidance
links to optional worked examples in Markdown. Their excerpts are checked against the executable
fixtures and can be read offline. Export is local only. Regenerate after changes. Do not install
duplicate names. Direct copying of the source skill directory alone omits shared references.

## Choose an entry point

For a feature request start with implement-feature. For a failure start with investigate-bug. For a
review start with review-changes. Use specialists only when their decision affects the result. A
typo usually needs none.

For a first product pilot, install `kotlin-concurrency` and `review-changes` from the pinned
checkout. Start with one read-only review. Record the skill name, source path or activation evidence
shown by the client, and which references the agent read. A separate task without a skill name can
check automatic selection. Record activation as unknown when the client provides no evidence.

| Skill                                                                  | Use when                                                                                                                    |
|------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| [kotlin-concurrency](skills/kotlin-concurrency/SKILL.md)               | Reviewing cancellation, stale callbacks, coroutine lifetimes, data races, or Flow and Channel delivery in Kotlin.           |
| [kotlin-api-design](skills/kotlin-api-design/SKILL.md)                 | Designing or reviewing Kotlin signatures, type boundaries, public visibility, extension receivers, or caller compatibility. |
| [compose-state-and-effects](skills/compose-state-and-effects/SKILL.md) | Mapping Compose screen state and UI intents or diagnosing ownership, lost actions, launches, restoration and effects.       |
| [compose-component-design](skills/compose-component-design/SKILL.md)   | Designing a reusable composable, reviewing modifier placement, public parameters, optional slots or component ownership.    |
| [compose-performance](skills/compose-performance/SKILL.md)             | Diagnosing jank, unnecessary recomposition, expensive layout or drawing, or a suspected stability regression.               |
| [compose-animations](skills/compose-animations/SKILL.md)               | Choosing Compose motion APIs, coordinating transitions or fixing interruptions, gesture handoff and exit behavior.          |
| [compose-focus-navigation](skills/compose-focus-navigation/SKILL.md)   | Fixing keyboard, D-pad, remote or hardware Tab movement, focus restoration or focus traps in Compose.                       |
| [compose-ui-testing](skills/compose-ui-testing/SKILL.md)               | Writing or repairing Compose UI tests, semantics selectors, interaction assertions, screenshots or synchronization.         |
| [material3-design-system](skills/material3-design-system/SKILL.md)     | Creating or auditing Material 3 themes, semantic tokens, typography, component variants and shared visual rules.            |
| [implement-figma-design](skills/implement-figma-design/SKILL.md)       | Translating supplied Figma frames, component variants, variables or approved screenshots into real Compose UI.              |
| [review-ui-accessibility](skills/review-ui-accessibility/SKILL.md)     | Auditing Compose screens for accessibility, touch targets, contrast, text scaling, RTL or screen reader behavior.           |
| [implement-feature](skills/implement-feature/SKILL.md)                 | Delivering an approved feature across application layers, including integration, error paths and verification.              |
| [investigate-bug](skills/investigate-bug/SKILL.md)                     | Reproducing a defect, diagnosing an unexpected result or delivering a scoped regression fix.                                |
| [refactor-code](skills/refactor-code/SKILL.md)                         | Simplifying existing code, moving responsibilities or removing duplication while preserving behavior.                       |
| [review-changes](skills/review-changes/SKILL.md)                       | Reviewing a codebase, implementation, branch or diff for correctness, maintainability, architecture and test gaps.         |
| [verify-implementation](skills/verify-implementation/SKILL.md)         | Checking readiness, verifying a fix, selecting acceptance tests or auditing evidence before completion.                     |

## Verification and boundaries

The local suite checks this repository's restricted metadata format, simple local Markdown file
links, required reference cycles, coverage of evaluation cases, install conflict handling, rollback
and standalone exports. It runs a [Python contract example](examples/request_generation.py) for
stale asynchronous responses. With `kotlinc` (1.5+) and `java` on PATH it also compiles and runs
the [connection mapper](examples/connection/ConnectionStateMapper.kt), the
[resolution review entry](examples/resolutions/ResolutionEntry.kt) and their structurally faulty counterparts
in temporary directories.

The [engineering evaluation suite](evals/README.md) organizes twelve Kotlin fixture families by the
engineering decision under test. They form a single Kotlin issue tracker with a
[workflow test](evals/TrackerFlow.kt). Start with the index to find an example of [dependency scopes](evals/dependency-scopes/test/IssueTrackerTest.kt),
[exhaustive state mapping](evals/exhaustive-state-mapping/assignment/README.md) or
[cross-feature review](evals/cross-feature-review/README.md).
The [implementation and review trials](evals/capabilities.md) include passing one agent's
code to another for a follow-up change. Local checks verify the supplied projects and
controls. The [matched comparisons](evals/comparisons.md) hold inputs fixed across toolkit
revisions and skill-selection modes. [Fresh-agent handoffs](evals/handoffs.md) measure whether
another agent can safely change the resulting code.

Without the tools, local checks report a skip. The [release checklist](docs/releasing.md)
requires `sh scripts/check.sh --release`, which fails if either tool is unavailable. These
fixtures do not exercise coroutine scheduling, Android, Compose rendering or a real product.

With the Codex CLI on PATH, optionally run `python3 -B scripts/discovery.py`. This probes the
experimental app-server skill list in an isolated profile without running a model task. Discovery
does not prove automatic selection or answer quality. Other clients are unverified. No hosted CI
result or device test is implied.

See [contributing](CONTRIBUTING.md), [changelog](CHANGELOG.md), [license](LICENSE)
and [upstream research](THIRD_PARTY_NOTICES.md).
