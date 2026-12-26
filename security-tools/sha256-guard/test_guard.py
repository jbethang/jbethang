import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

GUARD = Path(__file__).with_name("guard.py")


class GuardTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name) / "sample"
        self.root.mkdir()
        self.manifest = Path(self.temp.name) / "baseline.json"
        (self.root / "keep.txt").write_text("keep", encoding="utf-8")
        (self.root / "remove.txt").write_text("remove", encoding="utf-8")

    def guard(self, command):
        return subprocess.run([sys.executable, str(GUARD), command, str(self.root),
                               "--manifest", str(self.manifest)],
                              capture_output=True, text=True)

    def test_unchanged(self):
        self.assertEqual(self.guard("init").returncode, 0)
        self.assertEqual(self.guard("check").returncode, 0)

    def test_added_removed_changed(self):
        self.assertEqual(self.guard("init").returncode, 0)
        (self.root / "remove.txt").unlink()
        (self.root / "added.txt").write_text("new", encoding="utf-8")
        (self.root / "keep.txt").write_text("different", encoding="utf-8")
        check = self.guard("check")
        self.assertEqual(check.returncode, 1)
        for text in ('[ADDED] "added.txt"', '[REMOVED] "remove.txt"', '[CHANGED] "keep.txt"'):
            self.assertIn(text, check.stdout)

    def test_no_overwrite(self):
        self.assertEqual(self.guard("init").returncode, 0)
        data = self.manifest.read_bytes()
        self.assertEqual(self.guard("init").returncode, 2)
        self.assertEqual(self.manifest.read_bytes(), data)

    def test_invalid_manifest(self):
        self.manifest.write_text(json.dumps({"format": 9}), encoding="utf-8")
        self.assertEqual(self.guard("check").returncode, 2)

    def test_manifest_inside_root(self):
        self.manifest = self.root / "baseline.json"
        self.assertEqual(self.guard("init").returncode, 0)
        self.assertEqual(self.guard("check").returncode, 0)

    def test_missing_baseline(self):
        self.assertEqual(self.guard("check").returncode, 2)


if __name__ == "__main__":
    unittest.main()
