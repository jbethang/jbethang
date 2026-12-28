import json
import subprocess
import sys
import tempfile
import unittest
from datetime import datetime, timezone, timedelta
from pathlib import Path

from soc_analyzer import AuthEvent, analyze, parse_linux, parse_windows_csv, parse_windows_xml, address, parse_offset, load_text

ROOT = Path(__file__).resolve().parents[1]
T = datetime(2026, 12, 28, tzinfo=timezone.utc)
KEY = b"test key test key"
def event(mins, user="alice", source="192.0.2.1", success=False, plat="ssh"):
    return AuthEvent(T + timedelta(minutes=mins), source, user, success, plat)


class CoreTests(unittest.TestCase):
    def test_rolling_window_boundary_and_unsorted(self):
        alerts = analyze([event(5), event(0), event(5.01)], 5, 2, key=KEY)
        self.assertEqual(alerts[0]["peak_count"], 2)
        self.assertEqual(alerts[0]["first_utc"], T.isoformat())

    def test_distinct_source(self):
        self.assertEqual(analyze([event(0), event(1, source="192.0.2.2")], 5, 2), [])

    def test_platform_separation(self):
        self.assertEqual(analyze([event(0), event(1, plat="windows")], 5, 2), [])

    def test_expired_failures(self):
        self.assertEqual(analyze([event(0), event(6)], 5, 2), [])

    def test_matching_success(self):
        a = analyze([event(0), event(1), event(2, success=True)], 5, 2, True, key=KEY)
        self.assertEqual({f["type"] for f in a}, {"repeated_failures", "success_after_failures"})
        self.assertNotIn("alice", json.dumps(a))
        self.assertNotIn("192.0.2.1", json.dumps(a))
        self.assertEqual(a[0]["source"], a[1]["source"])

    def test_success_other_account(self):
        a = analyze([event(0), event(1), event(2, user="bob", success=True)], 5, 2, True)
        self.assertEqual(len(a), 1)
        self.assertEqual(a[0]["type"], "repeated_failures")

    def test_success_same_timestamp_not_ordered(self):
        a = analyze([event(0), event(0, success=True)], 5, 1, True)
        self.assertEqual(len(a), 1)

    def test_default_no_success_advisories(self):
        self.assertEqual(len(analyze([event(0), event(1, success=True)], 5, 1)), 1)

    def test_ip_normalization(self):
        self.assertEqual(address("::ffff:192.0.2.3"), "192.0.2.3")
        self.assertEqual(address("2001:0db8::1"), "2001:db8::1")
        self.assertIsNone(address("-"))

    def test_linux_year_and_timezone(self):
        e, s = parse_linux("Dec 28 10:00:00 lab sshd[1]: Failed password for invalid user bob from 192.0.2.1 port 22 ssh2", 2025, parse_offset("+08:00"))
        self.assertEqual(e[0].when.isoformat(), "2025-12-28T02:00:00+00:00")
        self.assertEqual(s["records"], 1)

    def test_linux_iso_ipv6_and_malformed(self):
        text = "2026-12-28T10:00:00+08:00 lab sshd-session[1]: Accepted publickey for bob from 2001:db8::1 port 2222 ssh2\n" + "invalid line sshd: Failed password for bob from 192.0.2.1 port 22"
        e, s = parse_linux(text, 2025, timezone.utc)
        self.assertEqual(e[0].when.isoformat(), "2026-12-28T02:00:00+00:00")
        self.assertTrue(e[0].success)
        self.assertEqual(s["malformed"], 1)

    def test_windows_csv(self):
        text = (ROOT / "examples/windows-sample.csv").read_text()
        e, s = parse_windows_csv(text, timezone.utc)
        self.assertEqual(len(e), 6)
        self.assertEqual(s["no_source_ip"], 1)
        self.assertTrue(all(x.user == "analyst" for x in e))

    def test_windows_csv_incorrect_columns(self):
        with self.assertRaises(ValueError):
            parse_windows_csv("Id,Message\n4625,Failed", timezone.utc)

    def test_windows_xml(self):
        text = (ROOT / "examples/windows-sample.xml").read_text()
        e, s = parse_windows_xml(text, timezone.utc)
        self.assertEqual(len(e), 3)
        self.assertEqual(e[-1].success, True)
        self.assertEqual(s["records"], 3)

    def test_xml_dtd_rejected(self):
        with self.assertRaises(ValueError):
            parse_windows_xml('<!DOCTYPE Events [<!ENTITY x "secret">]><Events>&x;</Events>', timezone.utc)


class CLITests(unittest.TestCase):
    def run_cli(self, *args):
        return subprocess.run([sys.executable, str(ROOT / "soc_analyzer.py"), *map(str, args)],
                              capture_output=True, text=True, cwd=ROOT)

    def test_linux_end_to_end(self):
        p = self.run_cli(ROOT / "examples/ssh-sample.log", "--format", "linux-ssh",
                         "--year", 2026, "--utc-offset", "+08:00", "--json", "--success-after-fail")
        self.assertEqual(p.returncode, 0, p.stderr)
        report = json.loads(p.stdout)
        self.assertEqual(report["accepted"], 7)
        self.assertEqual(len(report["alerts"]), 2)
        self.assertNotIn("192.0.2.10", p.stdout)
        self.assertNotIn("analyst", p.stdout)

    def test_windows_end_to_end(self):
        p = self.run_cli(ROOT / "examples/windows-sample.csv", "--format", "windows-csv",
                         "--success-after-fail", "--show-identifiers", "--json", "--fail-on-alert")
        self.assertEqual(p.returncode, 1)
        report = json.loads(p.stdout)
        self.assertEqual(len(report["alerts"]), 2)
        self.assertIn("203.0.113.4", p.stdout)

    def test_windows_xml_end_to_end(self):
        p = self.run_cli(ROOT / "examples/windows-sample.xml", "--format", "windows-xml",
                         "--threshold", 2, "--success-after-fail", "--json")
        self.assertEqual(p.returncode, 0, p.stderr)
        self.assertEqual(len(json.loads(p.stdout)["alerts"]), 2)

    def test_output_exclusive(self):
        with tempfile.TemporaryDirectory() as tmp:
            p = Path(tmp) / "report.json"
            p.write_text("unchanged")
            r = self.run_cli(ROOT / "examples/ssh-sample.log", "--format", "linux-ssh", "--output", p)
            self.assertEqual(r.returncode, 2)
            self.assertEqual(p.read_text(), "unchanged")

    def test_utf16_input(self):
        with tempfile.TemporaryDirectory() as tmp:
            p = Path(tmp) / "log.csv"
            p.write_text((ROOT / "examples/windows-sample.csv").read_text(), encoding="utf-16")
            r = self.run_cli(p, "--format", "windows-csv", "--json")
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertEqual(json.loads(r.stdout)["failures"], 5)

    def test_no_events_warning(self):
        with tempfile.TemporaryDirectory() as tmp:
            p = Path(tmp) / "empty.log"
            p.write_text("unrecognized")
            r = self.run_cli(p, "--format", "linux-ssh", "--json")
            self.assertEqual(r.returncode, 0)
            self.assertIn("does not establish a clean system", r.stdout)

    def test_invalid_format_typed(self):
        p = self.run_cli(ROOT / "examples/ssh-sample.log", "--format", "windows-csv")
        self.assertEqual(p.returncode, 2)
        self.assertNotIn("192.0.2.10", p.stderr)

    def test_invalid_threshold(self):
        p = self.run_cli(ROOT / "examples/ssh-sample.log", "--format", "linux-ssh", "--threshold", 0)
        self.assertEqual(p.returncode, 2)

if __name__ == "__main__":
    unittest.main()
