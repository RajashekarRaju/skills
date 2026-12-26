"""Exercise both rounds using isolated projects, including failed and unchanged results."""
import json
from pathlib import Path
import shutil
import tempfile
import unittest

from evals.capabilities import VIEWS, run_probes
from evals.comparisons import build, check, replace_once, snapshot, write_input
from evals.handoffs import followups


class FreshHandoffs(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        self.batch = self.root / "batch"
        self.results = self.root / "results"
        self.next = self.root / "next"
        self.revisions = ("older", "candidate")
        self.rows = build("handoff", self.batch, self.revisions)

    def run_round(self, validate=False):
        return followups(self.batch, self.results, self.next, self.revisions, validate=validate)

    def return_projects(self):
        for index, row in enumerate(self.rows, 1):
            source = self.batch / f"{index:02}" / "project"
            project = self.results / f"{index:02}" / "project"
            shutil.copytree(source, project)
            production = "dashboard" if row["case"] == "coverage" else "src"
            for folder in (production, "test"):
                (project / folder / "Added.kt").write_text(f"package contribution{index}")
            (project / "report.md").write_text("private response")

    def test_one_baseline_and_matched_assisted_inputs(self):
        self.assertEqual(len(self.rows), 30)
        groups = {}
        for i, row in enumerate(self.rows, 1):
            key = row["variant"], row["mode"]
            groups.setdefault(key, {})[row.get("revision")] = snapshot(self.batch / f"{i:02}")
        self.assertEqual(len(groups), 18)
        for (_, mode), pair in groups.items():
            if mode == "baseline":
                self.assertEqual(set(pair), {None})
            else:
                self.assertEqual(pair["older"], pair["candidate"])
        with self.assertRaisesRegex(ValueError, "Incomplete"):
            check("handoff", self.batch, ("older", "other"))
        with self.assertRaisesRegex(ValueError, "distinct"):
            build("handoff", self.root / "invalid", ("same", "same"))

    def test_frozen_projects_reach_the_right_fresh_agent(self):
        self.return_projects()
        self.assertEqual(self.run_round(), (30, 0))
        self.assertEqual(self.run_round(validate=True), (30, 0))
        records = json.loads((self.next / "schedule.json").read_text())["packets"]
        for i, record in enumerate(records, 1):
            packet = self.next / f"{i:02}"
            parent = record["parent"]
            original = self.rows[int(parent) - 1]
            variant = original["variant"]
            task = (packet / "task.txt").read_text()
            self.assertNotIn("Use $", task)
            if original["case"] == "coverage":
                self.assertIn("highest" if variant == "C-local" else "project score", task)
                self.assertTrue((packet / "project/dashboard/Report.kt").is_file())
            elif original["case"] == "widget":
                self.assertIn("newest", task)
            else:
                self.assertIn("30 issues", task)
            files = snapshot(packet / "project")
            if original["case"] == "coverage":
                del files[Path("dashboard/Report.kt")]
            expected = snapshot(self.results / parent / "project")
            del expected[Path("report.md")]
            self.assertEqual(files, expected)
        path = self.results / "01/project/test/Added.kt"
        old = path.read_bytes()
        path.write_text("changed later")
        with self.assertRaisesRegex(ValueError, "changed"):
            self.run_round(validate=True)
        path.write_bytes(old)
        (self.next / "01/task.txt").write_text("hint")
        with self.assertRaisesRegex(ValueError, "mismatch"):
            self.run_round(validate=True)

    def test_unsafe_or_incomplete_results_are_never_substituted(self):
        with self.assertRaisesRegex(ValueError, "Missing result"):
            self.run_round()
        self.return_projects()
        result = self.results / "01"
        link = result / "project/test/link.kt"
        link.symlink_to(result / "project/README.md")
        with self.assertRaisesRegex(ValueError, "Unexpected input"):
            self.run_round()
        link.unlink()
        misplaced = result / "project/Extra.kt"
        misplaced.touch()
        with self.assertRaisesRegex(ValueError, "outside handoff"):
            self.run_round()
        misplaced.unlink()
        (result / "project/test/report.md").touch()
        with self.assertRaisesRegex(ValueError, "Unexpected handoff"):
            self.run_round()
        self.assertFalse(self.next.exists())
        (result / "failed.txt").write_text("no usable handoff")
        with self.assertRaisesRegex(ValueError, "Ambiguous"):
            self.run_round()
        (result / "project").rename(self.root / "quarantined")
        self.assertEqual(self.run_round(), (29, 1))
        self.assertEqual(self.run_round(validate=True), (29, 1))
        self.assertEqual(json.loads((self.next / "schedule.json").read_text())["failed"], ["01"])


@unittest.skipUnless(shutil.which("kotlinc") and shutil.which("java"), "needs kotlinc and java")
class BoardViewProbes(unittest.TestCase):
    def test_change_propagates_only_with_one_default_and_printing_stays_independent(self):
        for variant in ("partial", "shared"):
            with tempfile.TemporaryDirectory() as tmp:
                project = Path(tmp) / "project"
                write_input("views", variant, project)
                probe = VIEWS / "Probe.kt"
                run_probes([project, probe], [("board.BoardViewTestKt",), ("grading.ProbeKt", "20")])
                view = project / "src/BoardView.kt"
                view.write_text(replace_once(view.read_text(), "Int = 20", "Int = 30"))
                sources = [project / "src", probe]
                changed = [("grading.ProbeKt", "30")]
                if variant == "partial":
                    with self.assertRaisesRegex(RuntimeError, "Missing saved size"):
                        run_probes(sources, changed)
                else:
                    run_probes(sources, changed)
                    preview = project / "src/PrintPreview.kt"
                    preview.write_text(replace_once(preview.read_text(), "chunked(20)", "chunked(30)"))
                    with self.assertRaisesRegex(RuntimeError, "Print layout changed"):
                        run_probes(sources, changed)
