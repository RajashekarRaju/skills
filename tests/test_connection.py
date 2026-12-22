"""Compile each presentation independently against the same observable contract."""
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


ROOT = Path(__file__).resolve().parents[1]
CONTROL = ROOT / "examples/connection"


@unittest.skipUnless(shutil.which("kotlinc") and shutil.which("java"), "needs kotlinc and java")
class Connection(unittest.TestCase):
    def run_cases(self, sources, *tests):
        with tempfile.TemporaryDirectory() as tmp:
            jar = Path(tmp) / "connection.jar"
            subprocess.run(["kotlinc", *sources, "-include-runtime", "-d", jar], check=True)
            for test in tests:
                subprocess.run(["java", "-cp", jar, f"connection.{test}Kt"], check=True)

    def test_control(self):
        self.run_cases([CONTROL], "ConnectionStateMapperTest", "ConnectionRouteTest")

    def test_faulty_preserves_behavior(self):
        self.run_cases([
            CONTROL / "Snapshot.kt",
            CONTROL / "Panel.kt",
            CONTROL / "test/ConnectionRouteTest.kt",
            ROOT / "evals/connection",
        ], "ConnectionRouteTest")
