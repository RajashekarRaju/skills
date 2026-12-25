# Contributing

Start with [the operating decisions](docs/decisions/0001-toolkit.md). Propose contract changes
before implementation. Use a small reproducible case and preserve a correct control. For new skills
follow [the authoring guide](templates/skill.md), add evaluation coverage and update the catalog.

Keep runtime guidance independent of individual applications. Use placeholders for naming
patterns and keep concrete synthetic fixtures in `examples/` and `evals/`. When adapting a lesson
from an application, check that it still works with a different domain and package structure.
Link optional worked examples from the relevant decision in a guideline. Keep excerpts in
`guidelines/references/` synchronized with tested sources. Add compiler-backed tests for new
Kotlin fixtures and check which standalone exports receive each example.

Name each Kotlin evaluation directory under `evals/` for the engineering decision it tests.
Add it to the [suite index](evals/README.md) and use its directory name as the `fixture`
in each matching [catalog case](evals/cases.json). Connect new tracker workflows to [the project check](evals/TrackerFlow.kt).
Keep product behavior in the sample project and any hints about the expected solution in evaluator-only material.

Runtime Markdown links use simple relative file paths with no spaces, fragments or reference
definitions. Keep required links acyclic. Name related optional skills in plain code. Use external
URLs for further reading only. The exporter currently supports Markdown-only skills. Update it and
add tests before introducing assets or scripts inside skills.

Run sh scripts/check.sh. Review the full diff for private content, unsafe instructions and
third-party terms. Keep change notes under Unreleased. Use Conventional Commits when authorized.
Include scope, verification evidence and remaining limitations with a proposed change.

Use the [release checklist](docs/releasing.md) to prepare and verify a release.
