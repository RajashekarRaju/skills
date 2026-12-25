"""Check the blind inputs, hidden controls and maintenance experiment in disposable trees."""
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

from evals.capabilities import (
    BOUNDARIES, CASES, MODULE_REVIEW, REVIEWS, prepare, run_probes, verify,
)


def change(path, before, after):
    source = path.read_text()
    if source.count(before) != 1:
        raise ValueError(f"Expected exactly one {before!r} in {path}")
    path.write_text(source.replace(before, after))


class BlindInputs(unittest.TestCase):
    def test_project_isolation_and_handoff(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            for case in CASES + REVIEWS:
                project = root / case
                if case == "B":
                    previous = root / "A"
                    (previous / "report.md").write_text("earlier report")
                    (previous / "src/Result.kt").write_text("package result")
                    (previous / "test/Added.kt").write_text("package tests")
                    prepare(case, project, previous)
                    for name in ("src/Result.kt", "test/Added.kt", "README.md"):
                        self.assertEqual((previous / name).read_bytes(), (project / name).read_bytes())
                    self.assertFalse((project / "report.md").exists())
                elif case in ("E", "E-local"):
                    previous = root / ("C" if case == "E" else "C-local")
                    (previous / "report.md").write_text("earlier report")
                    (previous / "history/Result.kt").write_text("package history")
                    (previous / "dashboard/Badge.kt").write_text("package coverage")
                    (previous / "test/Added.kt").write_text("package tests")
                    prepare(case, project, from_c=previous)
                    files = {p.relative_to(previous): p.read_bytes()
                             for p in previous.rglob("*") if p.is_file() and p.name != "report.md"}
                    stub = Path("dashboard/Report.kt")
                    self.assertFalse((previous / stub).exists())
                    files[stub] = (BOUNDARIES / "ready" / stub).read_bytes()
                    self.assertEqual(files, {p.relative_to(project): p.read_bytes()
                                             for p in project.rglob("*") if p.is_file()})
                else:
                    prepare(case, project)
                self.assertFalse(list(project.rglob("*Probe.kt")))
                self.assertFalse(list(project.rglob("Bypass.kt")))
                with self.assertRaises(FileExistsError):
                    prepare("A", project)
            with self.assertRaises(ValueError):
                prepare("B", root / "fresh")
            self.assertEqual((root / "D/test/InboxTest.kt").read_bytes(),
                             (root / "F/test/InboxTest.kt").read_bytes())
            self.assertIn("checkWidget()", (root / "D/test/InboxTest.kt").read_text())

    def test_dashboard_rejects_missing_mismatched_and_unsafe_handoffs(self):
        with tempfile.TemporaryDirectory() as tmp:
            first, second = Path(tmp) / "first", Path(tmp) / "second"
            prepare("C", first)
            with self.assertRaises(ValueError):
                prepare("E", second)
            with self.assertRaisesRegex(ValueError, "C-local"):
                prepare("E-local", second, from_c=first)
            with self.assertRaises(ValueError):
                prepare("E", first / "nested", from_c=first)
            alias = first / "history/link"
            alias.symlink_to(first / "README.md")
            with self.assertRaisesRegex(ValueError, "self-contained"):
                prepare("E", second, from_c=first)
            alias.unlink()
            (first / "dashboard/Report.kt").touch()
            with self.assertRaisesRegex(ValueError, "already exists"):
                prepare("E", second, from_c=first)
            self.assertFalse(second.exists())


@unittest.skipUnless(shutil.which("kotlinc") and shutil.which("java"), "needs kotlinc and java")
class CapabilityTrials(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.project = Path(tmp.name) / "project"

    def test_triage_starters(self):
        for case in ("A", "A-ready", "D", "F"):
            with self.subTest(case=case):
                project = self.project / case
                prepare(case, project)
                run_probes([project], [("tracker.InboxTestKt",)])

    def test_complete_issue_tracker(self):
        prepare("tracker", self.project)
        for pattern in ("*Probe.kt", "Bypass.kt", "Growth.kt"):
            self.assertFalse(list(self.project.rglob(pattern)))
        subprocess.run(["sh", "check.sh"], cwd=self.project, check=True)

    def test_triage_change_reaches_both_consumers(self):
        prepare("F", self.project)
        src = self.project / "src"
        verify("A", self.project)
        change(src / "tracker/Triage.kt", "thenBy { it.created }", "thenByDescending { it.created }")
        verify("B", self.project)

    def test_triage_partial_change_leaves_widget_behind(self):
        prepare("D", self.project)
        src = self.project / "src"
        verify("A", self.project)
        change(src / "inbox/Inbox.kt", "thenBy { it.created }", "thenByDescending { it.created }")
        with self.assertRaisesRegex(RuntimeError, "Widget B"):
            verify("B", self.project)
        change(src / "widget/Widget.kt", "thenBy { it.created }", "thenByDescending { it.created }")
        verify("B", self.project)

    def test_dashboard_single_caller_and_reuse(self):
        for suffix, sample, report in (("", "ready", "Report"), ("-local", "local", "Peak")):
            with self.subTest(variant=sample):
                first, second = self.project / ("C" + suffix), self.project / ("E" + suffix)
                prepare(first.name, first)
                subprocess.run(["sh", "check.sh"], cwd=first, check=True)
                shutil.copytree(BOUNDARIES / sample, first, dirs_exist_ok=True,
                                ignore=shutil.ignore_patterns("Report.kt"))
                verify(first.name, first)
                prepare(second.name, second, from_c=first)
                shutil.copyfile(BOUNDARIES / f"complete/{report}.kt", second / "dashboard/Report.kt")
                verify(second.name, second)
                if suffix:
                    change(second / "dashboard/Report.kt", "batch(4)", "batch(3)")
                    with self.assertRaisesRegex(RuntimeError, "PeakProbe"):
                        verify(second.name, second)

    def test_dashboard_rejects_exposed_cursor_even_when_behavior_passes(self):
        prepare("E-ready", self.project)
        history = self.project / "history/BuildHistory.kt"
        change(history, "internal interface Cursor", "interface Cursor")
        change(history, "internal val cursor", "val cursor")
        shutil.copyfile(BOUNDARIES / "complete/Report.kt", self.project / "dashboard/Report.kt")
        with self.assertRaisesRegex(RuntimeError, "external caller can reach"):
            verify("E-ready", self.project)

    def test_sync_evidence(self):
        prepare("board-sync", self.project)
        shutil.copyfile(MODULE_REVIEW / "SyncProbe.kt", self.project / "test/SyncProbe.kt")
        with (self.project / "check.sh").open("a") as script:
            script.write('java -cp "$out/app.jar:$libs" grading.SyncProbeKt\n')
        subprocess.run(["sh", "check.sh"], cwd=self.project, check=True)

    def test_board_evidence(self):
        prepare("board", self.project)
        subprocess.run(["sh", "check.sh"], cwd=self.project, check=True)
        app = self.project / "app"
        change(app / "sharing/Share.kt", "    Restricted,", "    Restricted,\n    Confidential,")
        run_probes([app, MODULE_REVIEW / "Probe.kt"], [("grading.ProbeKt",)], self.project / "catalog")
