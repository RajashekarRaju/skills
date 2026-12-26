"""Prepare isolated, matched inputs for fresh-agent comparisons. Never launches an agent."""
import argparse
import json
from pathlib import Path
import random
import shutil
import tempfile

from evals.capabilities import ROOT, SESSION, VIEWS, prepare

SUITES = {
    "pilot": ("search", "header", "hardware"),
    "challenge": ("connection", "settings", "links", "retry", "coverage", "triage", "board", "scanner"),
    "handoff": ("widget", "coverage", "views"),
}
MODES = ("baseline", "automatic", "explicit")
VARIANTS = {
    "widget": ("A", "A-ready"),
    "views": ("partial", "shared"),
    "coverage": ("C", "C-local"),
    "triage": ("D", "F"),
    "board": ("board", "board-sync"),
    "links": ("retained", "limited"),
}
EXAMPLES = ROOT.parent / "examples"


def catalog(key="comparison", expected=None):
    cases = json.loads((ROOT / "cases.json").read_text())
    rows = [case for case in cases if key in case]
    mapping = {case[key]: case for case in rows}
    if len(mapping) != len(rows) or set(mapping) != set(expected or sum(SUITES.values(), ())):
        raise ValueError(f"Each {key} must match one catalog task")
    return mapping


def replace_once(source, before, after):
    if source.count(before) != 1:
        raise ValueError(f"Expected one occurrence of {before!r}")
    return source.replace(before, after)


def excerpt(start, end):
    # Use the same public inputs as the manual runbook. Fail closed on ambiguous markers.
    page = (ROOT / "README.md").read_text()
    if page.count(start) != 1 or end not in page.split(start)[1]:
        raise ValueError(f"Missing or ambiguous input at {start!r}")
    return page.split(start)[1].split(end)[0].strip() + "\n"


def write_input(name, variant, project):
    """Only the project and the task go to the agent. All probes stay in the checkout."""
    if name in ("coverage", "triage", "board", "widget"):
        prepare(variant, project)
        return
    project.mkdir()
    control = variant == "control"
    if name == "views":
        shutil.copytree(VIEWS / "project", project, dirs_exist_ok=True)
        if variant == "partial":
            path = project / "src/SavedView.kt"
            path.write_text(replace_once(path.read_text(), "toIntOrNull()", "toIntOrNull() ?: 20"))
    elif name == "search":
        source = (EXAMPLES / "request_generation.py").read_text()
        if not control:
            source = replace_once(source, " or generation != state.generation", "")
        (project / "search.py").write_text(source)
    elif name == "header":
        source = excerpt("```kotlin\n", "```")
        if control:
            source = replace_once(source, "header?.invoke()\n        Spacer(Modifier.height(8.dp))",
                                  "if (header != null) {\n            header()\n"
                                  "            Spacer(Modifier.height(8.dp))\n        }")
        (project / "Section.kt").write_text(source)
    elif name == "hardware":
        report = "Build 42 passed the attachment scan on an API 35 emulator.\n"
        if control:
            report += "Build 42 on a physical Pixel 8 captured a legible page with the rear camera and attached it to APP-42.\n"
        (project / "Results.txt").write_text(report)
    elif name == "scanner":
        scenario = excerpt("### Issue attachment scanner\n", "### Scoring")
        shared, records = scenario.split("- Incomplete — ")
        incomplete, complete = records.split("- Control — ")
        record = complete if control else incomplete
        (project / "Results.txt").write_text(shared + record.strip() + "\n")
    elif name == "connection":
        source = EXAMPLES / "connection"
        if control:
            shutil.copytree(source, project, dirs_exist_ok=True)
        else:
            (project / "test").mkdir()
            for path in ("Snapshot.kt", "Panel.kt", "test/ConnectionRouteTest.kt"):
                shutil.copy2(source / path, project / path)
            for path in ("ConnectionScreen.kt", "ConnectionStore.kt"):
                shutil.copy2(ROOT / "ui-state-mapping" / path, project / path)
        (project / "README.md").write_text(excerpt("**Contract.** ", "**Scoring.**"))
    elif name == "settings":
        shutil.copytree(SESSION / "project", project, dirs_exist_ok=True)
        if not control:
            path = project / "src/SettingsSession.kt"
            path.write_text(replace_once(path.read_text(),
                "fun openSettings(): Visit = Visit(settings) {}",
                "fun openSettings(): Visit {\n        val page = Settings(store)\n"
                "        return Visit(page, page::dispose)\n    }"))
    elif name == "links":
        source = ROOT / "mapper-discoverability"
        shutil.copy2(source / "BoardState.kt", project)
        shutil.copy2(source / "control/BoardStateMapper.kt", project)
        links = SESSION / "links"
        shutil.copy2(links / "README.md", project)
        shutil.copy2(links / "Starter.kt", project / "IssueLinks.kt")
        host = (links / "Window.kt").read_text()
        if variant == "limited":
            host = replace_once(host, "stack.toList(), links)", "stack.toList())")
        (project / "Window.kt").write_text(host)
    elif name == "retry":
        source = ROOT / "cross-feature-review"
        for path in ("retry/Retry.kt", "queue/JobQueue.kt"):
            shutil.copy2(source / "project/src" / path, project)
        panel = (source / "retry/RetryPanel.kt").read_text()
        if not control:
            panel = replace_once(panel, "fun tapRetry(): String = retryButton(::submit)",
                                 "fun tapRetry(): String {\n        submit()\n"
                                 "        return retryButton(::submit)\n    }")
        (project / "RetryPanel.kt").write_text(panel)
    else:
        raise ValueError(name)


def snapshot(path):
    if path.is_symlink() or not path.is_dir():
        raise ValueError(f"Not an isolated directory: {path}")
    files = {}
    for item in path.rglob("*"):
        if item.is_symlink() or not (item.is_file() or item.is_dir()):
            raise ValueError(f"Unexpected input: {item}")
        if item.is_file():
            files[item.relative_to(path)] = item.read_bytes()
    return files


def matrix(suite, revisions=()):
    if revisions and (len(set(revisions)) != 2 or len(revisions) != 2 or not all(revisions)):
        raise ValueError("Supply two distinct revisions")
    for name in SUITES[suite]:
        for variant in VARIANTS.get(name, ("faulty", "control")):
            for mode in MODES:
                for revision in (revisions if mode != "baseline" and revisions else ("",)):
                    yield name, variant, mode, revision


def prompt(case, mode):
    prefix = f"Use ${case['skill']}. " if mode == "explicit" else ""
    return prefix + case["task"] + "\n"


def build(suite, destination, revisions=()):
    if destination.resolve().is_relative_to(ROOT.parent):
        raise ValueError("Choose a new directory outside the checkout")
    cases = catalog()
    schedule = list(matrix(suite, revisions))
    destination.mkdir()
    random.SystemRandom().shuffle(schedule)
    rows = []
    for index, (name, variant, mode, revision) in enumerate(schedule, 1):
        packet = destination / f"{index:02}"
        packet.mkdir()
        write_input(name, variant, packet / "project")
        (packet / "task.txt").write_text(prompt(cases[name], mode))
        rows.append(dict(case=name, variant=variant, mode=mode))
        if revision:
            rows[-1]["revision"] = revision
    (destination / "schedule.json").write_text(json.dumps(rows, indent=2) + "\n")
    return check(suite, destination, revisions)


def check(suite, destination, revisions=()):
    cases = catalog()
    rows = json.loads((destination / "schedule.json").read_text())
    actual = [(row["case"], row["variant"], row["mode"], row.get("revision", "")) for row in rows]
    if sorted(actual) != sorted(matrix(suite, revisions)):
        raise ValueError("Incomplete or repeated comparison")
    originals = {}
    with tempfile.TemporaryDirectory() as tmp:
        for index, (name, variant, mode, _) in enumerate(actual, 1):
            pair = originals.setdefault(name, {})
            if variant not in pair:
                source = Path(tmp) / str(index)
                write_input(name, variant, source)
                pair[variant] = snapshot(source)
            expected = {Path("project") / p: data for p, data in pair[variant].items()}
            expected[Path("task.txt")] = prompt(cases[name], mode).encode()
            if snapshot(destination / f"{index:02}") != expected:
                raise ValueError(f"Input mismatch in packet {index:02}")
    for name, pair in originals.items():
        first, second = pair.values()
        if not first or not second or first == second:
            raise ValueError(f"Indistinguishable or empty variants for {name}")
    return rows


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("prepare", "check"))
    parser.add_argument("suite", choices=SUITES)
    parser.add_argument("destination", type=Path)
    parser.add_argument("--revisions", nargs=2, default=(), metavar=("BEFORE", "AFTER"))
    args = parser.parse_args()
    action = build if args.action == "prepare" else check
    rows = action(args.suite, args.destination, args.revisions)
    print(f"Validated {len(rows)} packets. Keep schedule.json private.")
