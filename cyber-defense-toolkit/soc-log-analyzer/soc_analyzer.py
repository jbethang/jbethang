#!/usr/bin/env python3
"""Offline, read-only authentication log triage. Python 3.9+."""
import argparse
import csv
import hashlib
import hmac
import io
import ipaddress
import json
import os
import re
import secrets
import sys
from collections import defaultdict, deque, Counter
from dataclasses import dataclass
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Optional
import xml.etree.ElementTree as ET

VERSION = "1.0.0"
UTC = timezone.utc
MAX_BYTES = 64 * 1024 * 1024
MONTHS = {month: index for index, month in enumerate(
    "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec".split(), 1)}
SSH = re.compile(
    r"\bsshd(?:-session)?(?:\[\d+\])?:\s+"
    r"(Failed|Accepted)\s+(?:password|publickey|keyboard-interactive(?:/pam)?|none)"
    r"\s+for\s+(?:invalid user\s+)?(.+?)\s+from\s+(\S+)\s+port\s+\d+\b",
    re.ASCII,
)
CLASSIC = re.compile(r"^([A-Z][a-z]{2})\s+(\d{1,2})\s+(\d{2}):(\d{2}):(\d{2})\s")
ISO = re.compile(r"^\s*(\d{4}-\d{2}-\d{2}[T ]\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:?\d{2})?)")
NS = "{http://schemas.microsoft.com/win/2004/08/events/event}"


@dataclass(frozen=True)
class AuthEvent:
    when: datetime
    source: str
    user: str
    success: bool
    platform: str


def parse_offset(value):
    if value in ("Z", "+00:00", "-00:00"):
        return UTC
    if not re.fullmatch(r"[+-]\d{2}:\d{2}", value):
        raise argparse.ArgumentTypeError("offset must look like +08:00, -05:00, or Z")
    sign = 1 if value.startswith("+") else -1
    hh, mm = map(int, value[1:].split(":"))
    if hh > 23 or mm > 59:
        raise argparse.ArgumentTypeError("invalid UTC offset")
    return timezone(sign * timedelta(hours=hh, minutes=mm))


def timestamp(value, tz):
    value = value.strip()
    if value.endswith("Z"):
        value = value[:-1] + "+00:00"
    result = datetime.fromisoformat(value)
    return (result.replace(tzinfo=tz) if result.tzinfo is None else result).astimezone(UTC)


def address(value):
    """Reject missing and non-IP values; canonicalize IPv4-mapped IPv6."""
    try:
        addr = ipaddress.ip_address(value.strip())
        if getattr(addr, "ipv4_mapped", None):
            addr = addr.ipv4_mapped
        return str(addr)
    except ValueError:
        return None


def linux_timestamp(line, year, tz):
    match = CLASSIC.match(line)
    if match:
        month, day, hour, minute, second = match.groups()
        return datetime(year, MONTHS[month], int(day), int(hour),
                        int(minute), int(second), tzinfo=tz).astimezone(UTC)
    match = ISO.match(line)
    if match:
        return timestamp(match.group(1), tz)
    raise ValueError("unrecognized timestamp")


def parse_linux(text, year, tz):
    events, stats = [], Counter()
    for line in text.splitlines():
        if not line.strip():
            continue
        stats["records"] += 1
        match = SSH.search(line)
        if not match:
            stats["unsupported"] += 1
            continue
        outcome, user, source = match.groups()
        source = address(source)
        if source is None:
            stats["no_source_ip"] += 1
            continue
        try:
            when = linux_timestamp(line, year, tz)
        except (ValueError, KeyError):
            stats["malformed"] += 1
            continue
        events.append(AuthEvent(when, source, user.strip(), outcome == "Accepted", "ssh"))
    return events, stats


def windows_record(event_id, when, source, user, tz, stats):
    stats["records"] += 1
    if str(event_id).strip() not in ("4624", "4625"):
        stats["unsupported"] += 1
        return None
    source = address(source or "")
    if not source:
        stats["no_source_ip"] += 1
        return None
    try:
        stamp = timestamp(when or "", tz)
    except ValueError:
        stats["malformed"] += 1
        return None
    return AuthEvent(stamp, source, (user or "").strip().casefold(),
                     str(event_id).strip() == "4624", "windows")


def parse_windows_csv(text, tz):
    reader = csv.DictReader(io.StringIO(text))
    fields = set(reader.fieldnames or [])
    required = {"TimeCreated", "IpAddress", "TargetUserName"}
    if not required <= fields or not ({"Id", "EventID"} & fields):
        raise ValueError("Windows CSV must include TimeCreated, Id or EventID, IpAddress, TargetUserName; use the export command in README")
    events, stats = [], Counter()
    for row in reader:
        e = windows_record(row.get("Id", row.get("EventID")), row.get("TimeCreated"),
                           row.get("IpAddress"), row.get("TargetUserName"), tz, stats)
        if e:
            events.append(e)
    return events, stats


def parse_windows_xml(text, tz):
    # ElementTree does not resolve arbitrary external entities, but prohibit
    # all DTD/entity declarations to avoid expansion and other surprises.
    if re.search(r"<!\s*(?:DOCTYPE|ENTITY)\b", text, re.IGNORECASE):
        raise ValueError("XML DTD/entity declarations are not accepted")
    try:
        root = ET.fromstring(text)
    except ET.ParseError:
        raise ValueError("invalid XML; export events within one <Events> root")
    events, stats = [], Counter()
    if root.tag not in ("Events", "Event", NS + "Events", NS + "Event"):
        raise ValueError("expected Windows event XML: <Event> or <Events>")
    nodes = [root] if root.tag in ("Event", NS + "Event") else list(root)
    for node in nodes:
        if node.tag not in ("Event", NS + "Event"):
            stats["unsupported"] += 1
            stats["records"] += 1
            continue
        ns = NS if node.tag.startswith(NS) else ""
        sysnode = node.find(ns + "System")
        if sysnode is None:
            stats["malformed"] += 1
            stats["records"] += 1
            continue
        eid = sysnode.findtext(ns + "EventID", default="")
        created = sysnode.find(ns + "TimeCreated")
        record = {d.get("Name"): d.text or "" for d in node.findall(ns + "EventData/" + ns + "Data")}
        e = windows_record(eid, created.get("SystemTime", "") if created is not None else "",
                           record.get("IpAddress"), record.get("TargetUserName"), tz, stats)
        if e:
            events.append(e)
    return events, stats


def load_text(path):
    with open(path, "rb") as handle:
        data = handle.read(MAX_BYTES + 1)
    if len(data) > MAX_BYTES:
        raise ValueError("input exceeds 64 MiB; rotate or split into smaller time-range exports")
    try:
        if data.startswith((b"\xff\xfe", b"\xfe\xff")):
            return data.decode("utf-16")
        return data.decode("utf-8-sig")
    except UnicodeDecodeError:
        raise ValueError("unsupported encoding; export as UTF-8 or UTF-16 with BOM")


def label(value, kind, key, reveal):
    if reveal:
        # Keep terminal output inert, including ESC, control characters,
        # Unicode bidi controls, and literal newlines.
        return "".join(ch if ch.isprintable() and ord(ch) >= 32 else "?" for ch in value)[:128]
    return kind + "-" + hmac.new(key, (kind + ":" + value).encode("utf-8"),
                                 hashlib.sha256).hexdigest()[:12]


def analyze(events, window, threshold, show_success=False, reveal=False, key=None):
    """One peak failure-window advisory per source & platform; no double-counting."""
    if key is None:
        key = secrets.token_bytes(32)
    groups = defaultdict(list)
    for event in events:
        groups[(event.platform, event.source)].append(event)
    alerts = []
    delta = timedelta(minutes=window)
    for (platform, source), rows in groups.items():
        rows.sort(key=lambda e: e.when)
        recent = deque()
        users = defaultdict(deque)
        best = ()
        best_size = 0
        success_alerts = []
        # Sorted rows; deque eviction keeps a linear-time rolling window.
        for e in rows:
            if not e.success:
                while recent and e.when - recent[0].when > delta:
                    recent.popleft()
                recent.append(e)
                if show_success and e.user:
                    q = users[e.user]
                    while q and e.when - q[0] > delta:
                        q.popleft()
                    q.append(e.when)
                if len(recent) > best_size:
                    best_size = len(recent)
                    # Store timestamps, not O(n²) copies of the whole deque.
                    best = (recent[0].when, recent[-1].when)
            elif show_success and e.user:
                q = users[e.user]
                while q and e.when - q[0] > delta:
                    q.popleft()
                # Strictly preceding events only: equal timestamps do not
                # establish ordering reliably.
                count = sum(1 for t in q if t < e.when)
                if count >= threshold:
                    success_alerts.append({
                        "type": "success_after_failures", "severity": "advisory",
                        "platform": platform,
                        "source": label(source, "source", key, reveal),
                        "account": label(e.user, "account", key, reveal),
                        "preceding_failures": count,
                        "success_at_utc": e.when.isoformat(),
                    })
                q.clear()
        if best_size >= threshold:
            alerts.append({"type": "repeated_failures", "severity": "advisory",
                           "platform": platform, "source": label(source, "source", key, reveal),
                           "peak_count": best_size, "first_utc": best[0].isoformat(),
                           "last_utc": best[1].isoformat()})
        alerts.extend(success_alerts)
    return sorted(alerts, key=lambda a: (-a.get("peak_count", a.get("preceding_failures", 0)),
                                           a["type"], a["source"]))


def text_report(report):
    lines = ["SOC Log Analyzer v" + VERSION,
             "Offline authentication triage | UTC timestamps",
             "Parsed events: {accepted}; failures: {failures}; successes: {successes}".format(**report),
             "Records: {records}; unsupported: {unsupported}; no source IP: {no_source_ip}; malformed: {malformed}".format(**report["parsing"]),
             f"Window: {report['window_minutes']} min | threshold: {report['threshold']} | findings: {len(report['alerts'])}",
             "Identifiers: " + ("explicitly revealed" if report["identifiers_revealed"] else "report-scoped pseudonyms")]
    if report["notes"]:
        lines.extend("NOTE: " + note for note in report["notes"])
    for alert in report["alerts"]:
        if alert["type"] == "repeated_failures":
            lines.append("[ADVISORY] {platform} {source}: {peak_count} failures ({first_utc} to {last_utc})".format(**alert))
        else:
            lines.append("[ADVISORY] {platform} {source}, {account}: success after {preceding_failures} failures at {success_at_utc}".format(**alert))
    lines.append("Findings are triage signals, not proof of compromise. Correlate with authorized records.")
    return "\n".join(lines) + "\n"


def cli(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter, epilog="""Examples:
  python3 soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --utc-offset +08:00
  python3 soc_analyzer.py examples/windows-sample.csv --format windows-csv --success-after-fail
  python3 soc_analyzer.py auth-local.log --format linux-ssh --year 2026 --json --output report.json
Only analyze logs you own or are authorized to review.""")
    argv=list(sys.argv[1:] if argv is None else argv)
    if argv == ["help"] or not argv:
        argv=["--help"]
    parser.add_argument("input", type=Path, help="local log file; never contacts a host")
    parser.add_argument("--format", required=True, choices=("linux-ssh", "windows-csv", "windows-xml"))
    parser.add_argument("--year", type=int, help="calendar year for classic syslog without a year; split files by year")
    parser.add_argument("--utc-offset", type=parse_offset, default=UTC,
                        help="offset for timestamps lacking a zone, e.g. +08:00 (default UTC)")
    parser.add_argument("--window", type=int, default=5, metavar="MINUTES")
    parser.add_argument("--threshold", type=int, default=5)
    parser.add_argument("--success-after-fail", action="store_true")
    parser.add_argument("--show-identifiers", action="store_true", help="include actual IP/account; protect the report")
    parser.add_argument("--json", action="store_true")
    parser.add_argument("--output", type=Path, help="create a new report file; will not overwrite")
    parser.add_argument("--fail-on-alert", action="store_true", help="exit 1 if an advisory exists")
    parser.add_argument("--version", action="version", version=VERSION)
    args = parser.parse_args(argv)
    if not 1 <= args.window <= 1440 or not 1 <= args.threshold <= 100000:
        parser.error("window must be 1–1440 minutes and threshold 1–100000")
    if args.year is not None and not 1970 <= args.year <= 9999:
        parser.error("year must be between 1970 and 9999")
    try:
        text = load_text(args.input)
        notes = []
        if args.format == "linux-ssh":
            year = args.year or datetime.now(UTC).year
            if args.year is None and any(CLASSIC.match(line) for line in text.splitlines()):
                notes.append(f"Classic dates assumed year {year}; set --year for archived logs.")
            events, stats = parse_linux(text, year, args.utc_offset)
        elif args.format == "windows-csv":
            events, stats = parse_windows_csv(text, args.utc_offset)
        else:
            events, stats = parse_windows_xml(text, args.utc_offset)
        notes.append("Naive timestamps use --utc-offset (UTC by default). Use a fixed-offset export or split at DST changes.")
        if not events:
            notes.append("No supported events with source IPs were parsed; this does not establish a clean system.")
        report = {"schema_version": 1, "tool_version": VERSION, "input_format": args.format,
                  "window_minutes": args.window, "threshold": args.threshold,
                  "accepted": len(events), "failures": sum(not e.success for e in events),
                  "successes": sum(e.success for e in events),
                  "parsing": {k: stats[k] for k in ("records", "unsupported", "no_source_ip", "malformed")},
                  "identifiers_revealed": args.show_identifiers, "notes": notes,
                  "alerts": analyze(events, args.window, args.threshold, args.success_after_fail, args.show_identifiers)}
        output = json.dumps(report, ensure_ascii=True, indent=2) + "\n" if args.json else text_report(report)
        if args.output:
            # Exclusive creation prevents replacing even the input file.
            flags = os.O_WRONLY | os.O_CREAT | os.O_EXCL
            fd = os.open(args.output, flags, 0o600)
            with os.fdopen(fd, "w", encoding="utf-8") as handle:
                handle.write(output)
        else:
            sys.stdout.write(output)
        return 1 if report["alerts"] and args.fail_on_alert else 0
    except (OSError, ValueError, csv.Error) as error:
        # Avoid exposing paths, raw input, credentials or terminal sequences.
        message = str(error) if isinstance(error, ValueError) else "could not read input or create new output; check path, permissions and format"
        message = "".join(c for c in message if c.isprintable())[:250]
        print("Error: " + message, file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(cli())
