"""Compile each version independently against the same observable contract."""
import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


ROOT = Path(__file__).resolve().parents[1]
CONTROL = ROOT / "examples/connection"
RESOLUTIONS = ROOT / "examples/resolutions"
STATUS = ROOT / "examples/status/Status.kt"
EXHAUSTIVENESS = ROOT / "evals/exhaustive-state-mapping"
STATUS_TEST = EXHAUSTIVENESS / "test/StatusTest.kt"
PLATFORM_REUSE = ROOT / "evals/platform-operation-reuse"
CROSS_FEATURE_REVIEW = ROOT / "evals/cross-feature-review"


class EvaluationCatalog(unittest.TestCase):
    def test_fixture_names_match_the_suite(self):
        suite = ROOT / "evals"
        cases = json.loads((suite / "cases.json").read_text())
        names = {case["fixture"] for case in cases if "fixture" in case}
        directories = {p.name for p in suite.iterdir() if p.is_dir() and any(p.rglob("*.kt"))}
        self.assertEqual(names, directories)


@unittest.skipUnless(shutil.which("kotlinc") and shutil.which("java"), "needs kotlinc and java")
class KotlinExamples(unittest.TestCase):
    def run_cases(self, package, sources, *tests, expected_failure=None):
        with tempfile.TemporaryDirectory() as tmp:
            jar = Path(tmp) / "fixture.jar"
            subprocess.run(["kotlinc", *sources, "-include-runtime", "-d", jar], check=True)
            for test in tests:
                command = ["java", "-cp", jar, f"{package}.{test}Kt"]
                if expected_failure is None:
                    subprocess.run(command, check=True)
                else:
                    result = subprocess.run(command, capture_output=True, text=True)
                    self.assertNotEqual(result.returncode, 0)
                    self.assertIn(expected_failure, result.stderr)

    def test_connection_control(self):
        self.run_cases("connection", [CONTROL], "ConnectionStateMapperTest", "ConnectionRouteTest")

    def test_faulty_connection_preserves_behavior(self):
        self.run_cases("connection", [
            CONTROL / "Snapshot.kt",
            CONTROL / "Panel.kt",
            CONTROL / "test/ConnectionRouteTest.kt",
            ROOT / "evals/ui-state-mapping",
        ], "ConnectionRouteTest")

    def test_resolution_control(self):
        self.run_cases("resolutions", [RESOLUTIONS], "ResolutionStateMapperTest", "ResolutionEntryTest")

    def test_faulty_entry_preserves_behavior(self):
        self.run_cases("resolutions", [
            RESOLUTIONS / "ResolutionContracts.kt",
            RESOLUTIONS / "test/ResolutionEntryTest.kt",
            ROOT / "evals/workflow-ownership",
        ], "ResolutionEntryTest")

    def test_comment_feed_and_editor_scopes(self):
        tracker = ROOT / "evals/dependency-scopes"
        for variant, failure in (("control", None), ("faulty", "independent=false visible=false")):
            with self.subTest(variant=variant):
                self.run_cases("issues", [tracker / "Comments.kt", tracker / variant, tracker / "test"],
                               "IssueTrackerTest", expected_failure=failure)

    def test_startup_placement_preserves_behavior(self):
        startup = ROOT / "evals/mapper-discoverability"
        common = [startup / "BoardState.kt", startup / "HomePanel.kt", startup / "test"]
        for variant in ("control", "faulty"):
            with self.subTest(variant=variant):
                self.run_cases("startup", [*common, startup / variant], "BoardTest")

    def test_status_mappings(self):
        self.run_cases("status", [STATUS, STATUS_TEST], "StatusTest")

    def test_status_assignment_silently_excludes_a_new_status(self):
        with tempfile.TemporaryDirectory() as tmp:
            project = shutil.copytree(EXHAUSTIVENESS / "assignment", Path(tmp) / "project")
            mapper = project / "Status.kt"
            shutil.copyfile(STATUS, mapper)
            shutil.copyfile(STATUS_TEST, project / "test/StatusTest.kt")
            self.run_cases("status", [project], "StatusTest", "AssignmentTest")
            # The display decision has been made. Will the compiler still ask about assignment?
            source = mapper.read_text().replace("    Closed,", "    Closed,\n    Blocked,", 1)
            mapper.write_text(source.replace(
                '        null -> "Unknown"',
                '        IssueStatus.Blocked -> "Blocked"\n        null -> "Unknown"', 1,
            ))
            self.run_cases("status", [project, EXHAUSTIVENESS / "Growth.kt"], "StatusTest", "AssignmentTest", "Growth")

    def test_status_enum_growth_requires_a_mapping(self):
        with tempfile.TemporaryDirectory() as tmp:
            grown = Path(tmp) / "Status.kt"
            source = STATUS.read_text()
            expanded = source.replace("    Closed,\n", "    Closed,\n    Reopened,\n", 1)
            self.assertNotEqual(expanded, source)
            grown.write_text(expanded)
            result = subprocess.run(
                ["kotlinc", grown, "-d", Path(tmp) / "fixture.jar"],
                capture_output=True, text=True,
            )
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("must be exhaustive", result.stderr)
            self.assertIn("Reopened", result.stderr)

            grown.write_text(expanded.replace(
                '        null -> "Unknown"',
                '        IssueStatus.Reopened -> "Reopened"\n        null -> "Unknown"',
                1,
            ))
            test = Path(tmp) / "StatusTest.kt"
            test.write_text(STATUS_TEST.read_text().replace(
                '        null to "Unknown",',
                '        IssueStatus.Reopened to "Reopened",\n        null to "Unknown",',
                1,
            ))
            self.run_cases("status", [grown, test], "StatusTest")

    def test_existing_export_and_clipboard(self):
        self.run_cases("fileexport", [PLATFORM_REUSE], "ExistingActionsTest")

    def test_bulk_trial_in_isolation(self):
        self.run_cases("bulk", [CROSS_FEATURE_REVIEW / "project"], "BulkTest")

    def test_bulk_review_evidence(self):
        with tempfile.TemporaryDirectory() as tmp:
            src = shutil.copytree(CROSS_FEATURE_REVIEW / "project/src", Path(tmp) / "src")
            retry = src / "retry/Retry.kt"
            source = retry.read_text()
            expanded = source.replace("    Done,\n", "    Done,\n    Canceled,\n", 1)
            self.assertNotEqual(expanded, source)
            retry.write_text(expanded)
            self.run_cases("bulk", [src, CROSS_FEATURE_REVIEW / "Probe.kt"], "Probe")
