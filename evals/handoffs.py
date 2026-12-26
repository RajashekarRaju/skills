"""Prepare blind second changes from frozen first-agent projects. Never runs returned code."""
import argparse
import hashlib
import json
from pathlib import Path
import random
import shutil
import tempfile

from evals.capabilities import ROOT, handoff, prepare
from evals.comparisons import catalog, check, prompt, snapshot

FOLLOWUP = {
    "A": "B", "A-ready": "B",
    "C": "E", "C-local": "E-local",
    "partial": "resize", "shared": "resize",
}


def digest(files):
    entries = sorted((str(p), hashlib.sha256(data).hexdigest()) for p, data in files.items())
    return hashlib.sha256(json.dumps(entries).encode()).hexdigest()


def transfer(task, source, project):
    # Only carry the project contract, implementation and tests into the fresh context.
    if task == "B":
        prepare(task, project, from_a=source)
    elif task in ("E", "E-local"):
        prepare(task, project, from_c=source)
    else:
        handoff(source, project, ("src", "test"), ("README.md",))
    transferred = snapshot(project)
    for path in transferred:
        if path not in (Path("README.md"), Path("check.sh")) and path.suffix != ".kt":
            raise ValueError(f"Unexpected handoff file: {path}")
    for path in source.rglob("*.kt"):
        if path.relative_to(source) not in transferred:
            raise ValueError(f"Source outside handoff directories: {path}")


def followups(batch, results, destination, revisions=(), *, validate=False):
    rows = check("handoff", batch, revisions)
    batch_id = digest(snapshot(batch))
    tasks = catalog("followup", FOLLOWUP.values())
    if destination.resolve().is_relative_to(ROOT.parent) or any(
        destination.resolve().is_relative_to(root.resolve()) for root in (results, batch)
    ):
        raise ValueError("Use a separate destination outside the checkout and inputs")
    # Preflight the entire round before writing any packets. Never replace a failed
    # attempt with a reference implementation or silently drop it from the denominator.
    scheduled = []
    failed = []
    for index, row in enumerate(rows, 1):
        parent = f"{index:02}"
        result = results / parent
        source = result / "project"
        if result.is_symlink() or source.is_symlink():
            raise ValueError(f"Expected an isolated result for {parent}")
        if (result / "failed.txt").is_file():
            if source.exists():
                raise ValueError(f"Ambiguous result for {parent}")
            failed.append(parent)
            continue
        if not source.is_dir():
            raise ValueError(f"Missing result for {parent}")
        task = FOLLOWUP[row["variant"]]
        scheduled.append(dict(parent=parent, task=task, source=digest(snapshot(source))))

    schedule = destination / "schedule.json"
    if validate:
        recorded = json.loads(schedule.read_text())
        if (recorded["batch"] != batch_id or recorded["failed"] != failed
                or sorted(recorded["packets"], key=lambda r: r["parent"]) != scheduled):
            raise ValueError("Results or pairings changed after handoff")
        scheduled = recorded["packets"]
    else:
        random.SystemRandom().shuffle(scheduled)

    with tempfile.TemporaryDirectory() as tmp:
        stage = Path(tmp)
        for index, row in enumerate(scheduled, 1):
            packet = stage / f"{index:02}"
            packet.mkdir()
            transfer(row["task"], results / row["parent"] / "project", packet / "project")
            (packet / "task.txt").write_text(prompt(tasks[row["task"]], "baseline"))
        if validate:
            actual = snapshot(destination)
            del actual[Path("schedule.json")]
            if actual != snapshot(stage):
                raise ValueError("Follow-up input mismatch")
        else:
            (stage / "schedule.json").write_text(
                json.dumps(dict(batch=batch_id, packets=scheduled, failed=failed), indent=2) + "\n"
            )
            shutil.copytree(stage, destination)
    return len(scheduled), len(failed)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("prepare", "check"))
    parser.add_argument("batch", type=Path)
    parser.add_argument("results", type=Path)
    parser.add_argument("destination", type=Path)
    parser.add_argument("--revisions", nargs=2, default=(), metavar=("BEFORE", "AFTER"))
    args = parser.parse_args()
    ready, failed = followups(args.batch, args.results, args.destination, args.revisions,
                              validate=args.action == "check")
    print(f"{ready} follow-ups, {failed} unavailable. Keep both schedules private.")
