"""Compile each version independently against the same observable contract."""
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


ROOT = Path(__file__).resolve().parents[1]
CONTROL = ROOT / "examples/connection"
PROOFS = ROOT / "examples/proofs"
LOANS = ROOT / "evals/loans"
KIOSK = ROOT / "evals/kiosk"
DISPATCH = ROOT / "examples/dispatch/Dispatch.kt"
DISPATCH_TEST = ROOT / "evals/exhaustiveness/test/DispatchTest.kt"
FILE_EXPORT = ROOT / "evals/file-export"
DEPOT = ROOT / "evals/depot"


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
            ROOT / "evals/connection",
        ], "ConnectionRouteTest")

    def test_proof_control(self):
        self.run_cases("proofs", [PROOFS], "ProofStateMapperTest", "ProofEntryTest")

    def test_faulty_entry_preserves_behavior(self):
        self.run_cases("proofs", [
            PROOFS / "ProofContracts.kt",
            PROOFS / "test/ProofEntryTest.kt",
            ROOT / "evals/proofs",
        ], "ProofEntryTest")

    def test_desk_identity(self):
        for variant, failure in (("control", None), ("faulty", "independent=false visible=false")):
            with self.subTest(variant=variant):
                self.run_cases("loans", [LOANS / "Loans.kt", LOANS / variant, LOANS / "test"],
                               "DeskTest", expected_failure=failure)

    def test_kiosk_placement_preserves_behavior(self):
        common = [KIOSK / "CheckInState.kt", KIOSK / "WelcomePanel.kt", KIOSK / "test"]
        for variant in ("control", "faulty"):
            with self.subTest(variant=variant):
                self.run_cases("kiosk", [*common, KIOSK / variant], "CheckInTest")

    def test_dispatch_mappings(self):
        self.run_cases("dispatch", [DISPATCH, DISPATCH_TEST], "DispatchTest")

    def test_dispatch_enum_growth_requires_a_mapping(self):
        with tempfile.TemporaryDirectory() as tmp:
            grown = Path(tmp) / "Dispatch.kt"
            source = DISPATCH.read_text()
            expanded = source.replace("    Sent,\n", "    Sent,\n    Returned,\n", 1)
            self.assertNotEqual(expanded, source)
            grown.write_text(expanded)
            result = subprocess.run(
                ["kotlinc", grown, "-d", Path(tmp) / "fixture.jar"],
                capture_output=True, text=True,
            )
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("must be exhaustive", result.stderr)
            self.assertIn("Returned", result.stderr)

            grown.write_text(expanded.replace(
                '        null -> "Unknown"',
                '        DispatchStatus.Returned -> "Returned"\n        null -> "Unknown"',
                1,
            ))
            test = Path(tmp) / "DispatchTest.kt"
            test.write_text(DISPATCH_TEST.read_text().replace(
                '        null to "Unknown",',
                '        DispatchStatus.Returned to "Returned",\n        null to "Unknown",',
                1,
            ))
            self.run_cases("dispatch", [grown, test], "DispatchTest")

    def test_existing_export_and_clipboard(self):
        self.run_cases("fileexport", [FILE_EXPORT], "ExistingActionsTest")

    def test_depot_trial_in_isolation(self):
        self.run_cases("depot", [DEPOT / "project"], "DeskTest")

    def test_depot_review_evidence(self):
        with tempfile.TemporaryDirectory() as tmp:
            src = shutil.copytree(DEPOT / "project/src", Path(tmp) / "src")
            returns = src / "returns/Returns.kt"
            source = returns.read_text()
            expanded = source.replace("    Returned,\n", "    Returned,\n    Damaged,\n", 1)
            self.assertNotEqual(expanded, source)
            returns.write_text(expanded)
            self.run_cases("depot", [src, DEPOT / "Probe.kt"], "Probe")
