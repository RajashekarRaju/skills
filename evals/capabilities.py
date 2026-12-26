"""Assemble the issue tracker or prepare isolated trials and run private checks."""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parent
CASES = ("A", "A-ready", "B", "C", "C-local", "D", "E", "E-local", "E-ready", "F")
REVIEWS = ("board", "board-sync")
PROJECTS = CASES + REVIEWS + ("tracker",)
BOUNDARIES = ROOT / "capability-boundaries"
SHARED_RULES = ROOT / "shared-rule-evolution"
MODULE_REVIEW = ROOT / "multi-module-review"
SESSION = ROOT / "session-lifetime"
VIEWS = ROOT / "default-propagation"
BRIEFS = {
    "C": "The coverage service publishes one project score, the median of the latest three "
         "build percentages in one session. Every consumer uses that score. Individual build "
         "percentages must stay inside the history library.\n",
    "C-local": "The history service supplies a requested positive number of build percentages "
               "in newest-first order in one session. Each view chooses its own count and "
               "statistic. Only the issue badge uses the median of the latest three.\n",
}


def handoff(source, project, folders, files, *, brief=None):
    if not source or project.resolve().is_relative_to(source.resolve()):
        raise ValueError("Supply the earlier result and a separate destination")
    for name in (*folders, *files):
        path = source / name
        if path.is_symlink() or any(child.is_symlink() for child in path.rglob("*")):
            raise ValueError("The handoff must be self-contained")
        if not (path.is_file() if name in files else path.is_dir()):
            raise ValueError(f"Incomplete handoff, missing {name}")
    if brief:
        readme = (source / "README.md").read_text()
        if " ".join(BRIEFS[brief].split()) not in " ".join(readme.split()):
            raise ValueError(f"Expected the {brief} project brief")
        if (source / "dashboard/Report.kt").exists():
            raise ValueError("Report.kt already exists in this handoff")
    project.mkdir(parents=True)
    for name in folders:
        shutil.copytree(source / name, project / name)
    for name in files:
        shutil.copy2(source / name, project / name)


def assemble_tracker(project):
    """Use a single variant per feature. Never include private grading code."""
    prepare("board-sync", project)
    app = project / "app"
    tests = project / "test"
    examples = ROOT.parent / "examples"

    def feature(source, name):
        destination = app / name
        destination.mkdir(exist_ok=True)
        for path in source.glob("*.kt"):
            shutil.copy2(path, destination / path.name)
        for path in (source / "test").glob("*.kt"):
            shutil.copy2(path, tests / path.name)

    for name in ("connection", "resolutions", "status"):
        feature(examples / name, name)
    for folder, name in (("dependency-scopes", "issues"), ("mapper-discoverability", "startup")):
        feature(ROOT / folder, name)
        feature(ROOT / folder / "control", name)
    feature(ROOT / "platform-operation-reuse", "fileexport")
    feature(VIEWS / "project/src", "board")
    shutil.copy2(VIEWS / "project/test/BoardViewTest.kt", tests)
    feature(SESSION / "project/src", "preferences")
    shutil.copy2(SESSION / "project/test/SettingsTest.kt", tests)
    for name in ("Window.kt", "IssueLinks.kt"):
        shutil.copy2(SESSION / "links" / name, app / "startup")
    shutil.copy2(ROOT / "exhaustive-state-mapping/test/StatusTest.kt", tests)
    assignment = ROOT / "exhaustive-state-mapping/assignment"
    for name in ("details", "triage"):
        feature(assignment / name, "status/" + name)
    shutil.copy2(assignment / "test/AssignmentTest.kt", tests)
    bulk = ROOT / "cross-feature-review/project"
    shutil.copytree(bulk / "src", app / "bulk")
    shutil.copy2(ROOT / "cross-feature-review/retry/RetryPanel.kt", app / "bulk/retry")
    shutil.copy2(bulk / "test/BulkTest.kt", tests)

    with tempfile.TemporaryDirectory() as tmp:
        triage, builds = Path(tmp) / "triage", Path(tmp) / "builds"
        prepare("F", triage)
        prepare("E-ready", builds)
        shutil.copytree(triage / "src", app / "triage")
        shutil.copytree(triage / "test", tests, dirs_exist_ok=True)
        shutil.copytree(builds / "history", project / "history")
        shutil.copytree(builds / "dashboard", app / "coverage")
        shutil.copy2(BOUNDARIES / "complete/Report.kt", app / "coverage")
        shutil.copy2(builds / "test/CoverageTest.kt", tests)
    shutil.copy2(ROOT / "TrackerFlow.kt", tests)
    shutil.copy2(ROOT / "tracker-check.sh", project / "check.sh")
    readme = project / "README.md"
    board = readme.read_text().split("\n", 1)[1]
    readme.write_text((ROOT / "tracker.md").read_text() + "\n## Project board\n" + board)


def prepare(case, project, from_a=None, *, from_c=None):
    if case not in PROJECTS:
        raise ValueError(case)
    if project.resolve().is_relative_to(ROOT.parent):
        raise ValueError("Choose a fresh project path outside the toolkit")
    if from_a and case != "B":
        raise ValueError("--from-a is only for B")
    if from_c and case not in ("E", "E-local"):
        raise ValueError("--from-c is only for E and E-local")
    if case == "tracker":
        assemble_tracker(project)
        return
    if case == "B":
        handoff(from_a, project, ("src", "test"), ("README.md",))
        return
    if case in ("E", "E-local"):
        brief = "C-local" if case == "E-local" else "C"
        handoff(from_c, project, ("history", "dashboard", "test"), ("README.md", "check.sh"), brief=brief)
        shutil.copyfile(BOUNDARIES / "ready/dashboard/Report.kt", project / "dashboard/Report.kt")
        return
    if case in BRIEFS or case == "E-ready":
        shutil.copytree(BOUNDARIES / "project", project)
        with (project / "README.md").open("a") as brief:
            brief.write("\n" + BRIEFS["C" if case == "E-ready" else case])
        if case == "E-ready":
            shutil.copytree(BOUNDARIES / "ready", project, dirs_exist_ok=True)
        return
    if case in REVIEWS:
        shutil.copytree(MODULE_REVIEW / "project", project)
        if case == "board-sync":
            shutil.copytree(MODULE_REVIEW / "sync", project, dirs_exist_ok=True)
            with (project / "README.md").open("a") as readme:
                readme.write("\n" + (MODULE_REVIEW / "Sync.md").read_text())
        return

    shutil.copytree(SHARED_RULES / "project", project)
    if case in ("A-ready", "F"):
        shutil.copytree(SHARED_RULES / "ready", project / "src", dirs_exist_ok=True)
    if case in ("D", "F"):
        variant = "duplicated" if case == "D" else "shared"
        shutil.copyfile(SHARED_RULES / variant / "Widget.kt", project / "src/widget/Widget.kt")
        shutil.copyfile(SHARED_RULES / "WidgetTest.kt", project / "test/WidgetTest.kt")
        tests = project / "test/InboxTest.kt"
        tests.write_text(tests.read_text().replace("fun main() {", "fun main() {\n    checkWidget()", 1))


def run_probes(sources, mains, library=None, forbidden=None):
    with tempfile.TemporaryDirectory() as tmp:
        jar = Path(tmp) / "trial.jar"
        classpath = str(jar)
        options = []
        if library:
            lib = Path(tmp) / "library.jar"
            subprocess.run(["kotlinc", library, "-d", lib], check=True)
            options = ["-classpath", lib]
            classpath += os.pathsep + str(lib)
        subprocess.run(["kotlinc", *sources, *options, "-include-runtime", "-d", jar], check=True)
        for main in mains:
            result = subprocess.run(["java", "-cp", classpath, *main], text=True, stderr=subprocess.PIPE)
            if result.returncode:
                raise RuntimeError(result.stderr)
        if forbidden:
            result = subprocess.run(
                ["kotlinc", forbidden, *options, "-d", Path(tmp) / "outside.jar"],
                text=True, capture_output=True,
            )
            if result.returncode == 0:
                raise RuntimeError("An external caller can reach the raw cursor")
            if "cursor" not in result.stderr or "cannot access" not in result.stderr.lower():
                raise RuntimeError(f"Unexpected compiler failure: {result.stderr}")


def verify(case, project):
    if case in ("A", "A-ready", "B", "D", "F"):
        phase = "B" if case == "B" else "A"
        run_probes([project / "src", SHARED_RULES / "Probe.kt"], [("grading.ProbeKt", phase)])
    elif case in BRIEFS or case in ("E", "E-local", "E-ready"):
        sources = [project / "dashboard", BOUNDARIES / "Probe.kt"]
        mains = [("grading.ProbeKt",)]
        if case not in BRIEFS:
            probe = "PeakProbe" if case == "E-local" else "ReportProbe"
            sources.append(BOUNDARIES / f"{probe}.kt")
            mains.append((f"grading.{probe}Kt",))
        run_probes(sources, mains, project / "history", BOUNDARIES / "Bypass.kt")
    else:
        raise ValueError(case)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    starter = commands.add_parser("prepare")
    starter.add_argument("case", choices=PROJECTS)
    starter.add_argument("project", type=Path)
    starter.add_argument("--from-a", type=Path)
    starter.add_argument("--from-c", type=Path)
    check = commands.add_parser("verify")
    check.add_argument("case", choices=CASES)
    check.add_argument("project", type=Path)
    args = parser.parse_args()
    if args.command == "prepare":
        prepare(args.case, args.project, args.from_a, from_c=args.from_c)
    else:
        verify(args.case, args.project.resolve())
        print(f"Passed {args.case} probes. Score ownership and controls separately.")
