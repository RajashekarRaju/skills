"""Exercise blind packet preparation and the behavior separating each new pair."""
import json
from pathlib import Path
import runpy
import shutil
import tempfile
import unittest

from evals.capabilities import ROOT, SESSION, run_probes
from evals.comparisons import SUITES, build, check, write_input


class ComparisonInputs(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)

    def test_all_suites_are_matched_and_blind(self):
        for suite, expected in (("pilot", 18), ("challenge", 48), ("handoff", 18)):
            batch = self.root / suite
            build(suite, batch)
            schedule = json.loads((batch / "schedule.json").read_text())
            self.assertEqual(len(schedule), expected)
            self.assertEqual({row["case"] for row in schedule}, set(SUITES[suite]))
            for i, row in enumerate(schedule, 1):
                packet = batch / f"{i:02}"
                self.assertEqual({f.name for f in packet.iterdir()}, {"project", "task.txt"})
                self.assertEqual((packet / "task.txt").read_text().startswith("Use $"),
                                 row["mode"] == "explicit")
                for forbidden in ("*Probe.kt", "Bypass.kt", "schedule.json", "cases.json"):
                    self.assertFalse(list(packet.rglob(forbidden)))
            with self.assertRaises(FileExistsError):
                build(suite, batch)

    def test_preflight_rejects_wrong_control_task_or_missing_mode(self):
        batch = self.root / "batch"
        build("pilot", batch)
        path = batch / "schedule.json"
        rows = json.loads(path.read_text())

        def header(variant):
            i = next(i for i, row in enumerate(rows, 1)
                     if row["case"] == "header" and row["variant"] == variant)
            return batch / f"{i:02}/project/Section.kt"

        working = header("control")
        original = working.read_bytes()
        working.write_bytes(header("faulty").read_bytes())
        with self.assertRaisesRegex(ValueError, "Input mismatch"):
            check("pilot", batch)
        working.write_bytes(original)
        (batch / "01/task.txt").write_text("different task")
        with self.assertRaisesRegex(ValueError, "Input mismatch"):
            check("pilot", batch)
        path.write_text(json.dumps(rows[:-1]))
        with self.assertRaisesRegex(ValueError, "Incomplete"):
            check("pilot", batch)

    def test_search_orders_cancellation_and_restart(self):
        for variant in ("faulty", "control"):
            project = self.root / variant
            write_input("search", variant, project)
            api = runpy.run_path(str(project / "search.py"))
            start, complete, cancel = (api[key] for key in ("start", "complete", "cancel"))
            first = start(api["State"]())
            second = start(first)
            stale = complete(second, first.generation, 9)
            self.assertEqual(stale == second, variant == "control")
            self.assertEqual(cancel(second, first.generation), second)
            zero = complete(second, second.generation, 0)
            self.assertEqual(zero.value, 0)
            self.assertEqual(complete(zero, first.generation, 9), zero)
            self.assertEqual(complete(zero, second.generation, 8), zero)
            canceled = cancel(second, second.generation)
            self.assertFalse(canceled.pending)
            self.assertEqual(complete(canceled, second.generation, 8), canceled)
            restarted = start(canceled)
            self.assertEqual(complete(restarted, second.generation, 8) == restarted,
                             variant == "control")


@unittest.skipUnless(shutil.which("kotlinc") and shutil.which("java"), "needs kotlinc and java")
class ComparisonProbes(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)

    def test_header_variants_have_different_call_sequences_only_when_absent(self):
        harness = self.root / "HeaderCheck.kt"
        harness.write_text("""
@Target(AnnotationTarget.TYPE, AnnotationTarget.FUNCTION)
annotation class Composable
private val calls = mutableListOf<String>()
fun Column(content: () -> Unit) = content()
object Modifier { fun height(size: Int) = size }
val Int.dp get() = this
fun Spacer(size: Int) { calls.add("space $size") }

fun main() {
    Section(header = { calls.add("header") }, content = { calls.add("body") })
    check(calls == listOf("header", "space 8", "body"))
    calls.clear()
    Section(header = null, content = { calls.add("body") })
    check(calls == listOf("body")) { "absent header emitted $calls" }
}
""")
        for variant in ("faulty", "control"):
            project = self.root / variant
            write_input("header", variant, project)
            if variant == "faulty":
                with self.assertRaisesRegex(RuntimeError, r"absent header emitted \[space 8, body\]"):
                    run_probes([project, harness], [("HeaderCheckKt",)])
            else:
                run_probes([project, harness], [("HeaderCheckKt",)])

    def test_immediate_settings_success_can_hide_lost_write(self):
        for variant in ("faulty", "control"):
            project = self.root / variant
            write_input("settings", variant, project)
            sources = [project, SESSION / "Probe.kt"]
            mains = [("preferences.SettingsTestKt",), ("preferences.ProbeKt",)]
            if variant == "faulty":
                with self.assertRaisesRegex(RuntimeError, "Lost pending choice on return"):
                    run_probes(sources, mains)
            else:
                run_probes(sources, mains)

    def test_recreation_requires_retention(self):
        for variant in ("retained", "limited"):
            project = self.root / variant
            write_input("links", variant, project)
            # Same feature implementation. Only the host lifetime varies.
            shutil.copy2(SESSION / "links/IssueLinks.kt", project)
            sources = [project, SESSION / "links/Probe.kt"]
            if variant == "limited":
                with self.assertRaisesRegex(RuntimeError, "Replayed after recreation"):
                    run_probes(sources, [("startup.ProbeKt",)])
            else:
                run_probes(sources, [("startup.ProbeKt",)])

    def test_retry_counts_before_acceptance(self):
        for variant in ("faulty", "control"):
            project = self.root / variant
            write_input("retry", variant, project)
            sources = [project, ROOT / "cross-feature-review/retry/Probe.kt"]
            if variant == "faulty":
                with self.assertRaisesRegex(RuntimeError, "One tap sent 2 requests"):
                    run_probes(sources, [("bulk.ProbeKt",)])
            else:
                run_probes(sources, [("bulk.ProbeKt",)])
