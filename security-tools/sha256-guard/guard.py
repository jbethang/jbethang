#!/usr/bin/env python3
"""SHA-256 Guard: local, read-only file integrity verification."""
import argparse
import hashlib
import json
import os
import re
import stat
import sys
from pathlib import Path

VERSION = "1.0.0"


def digest(path):
    h = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def inventory(root, manifest):
    """Hash regular files only; do not follow symbolic links."""
    result = {}
    def fail(error):
        raise error
    for directory, folders, names in os.walk(root, followlinks=False, onerror=fail):
        current = Path(directory)
        folders[:] = sorted(name for name in folders
                            if not (current / name).is_symlink())
        for name in sorted(names):
            path = current / name
            mode = path.lstat().st_mode
            if not stat.S_ISREG(mode) or path.resolve() == manifest:
                continue
            result[path.relative_to(root).as_posix()] = digest(path)
    return result


def load_manifest(manifest):
    data = json.loads(manifest.read_text(encoding="utf-8"))
    if not isinstance(data, dict) or data.get("format") != 1 or data.get("algorithm") != "sha256":
        raise ValueError("Unsupported or invalid baseline format")
    files = data.get("files")
    if not isinstance(files, dict) or any(
        not isinstance(k, str) or not isinstance(v, str) or
        re.fullmatch(r"[0-9a-f]{64}", v) is None for k, v in files.items()
    ):
        raise ValueError("Invalid baseline file hashes")
    return files


def run(argv=None):
    parser = argparse.ArgumentParser(
        description="Track unexpected local file changes using SHA-256.")
    parser.add_argument("--version", action="version", version=VERSION)
    sub = parser.add_subparsers(dest="command", required=True)
    for command, help_text in (("init", "Create a trusted baseline"),
                               ("check", "Compare files with a baseline")):
        p = sub.add_parser(command, help=help_text)
        p.add_argument("folder", type=Path, help="Folder you own or are authorized to audit")
        p.add_argument("--manifest", type=Path, required=True, help="Baseline JSON path")
    args = parser.parse_args(argv)
    try:
        root = args.folder.resolve(strict=True)
        if not root.is_dir():
            raise ValueError("Folder must be a directory")
        if args.manifest.is_symlink():
            raise ValueError("Baseline must not be a symbolic link")
        manifest = args.manifest.resolve()
        if args.command == "init":
            if manifest.exists():
                raise FileExistsError("Baseline already exists. Choose a new manifest path.")
            files = inventory(root, manifest)
            with manifest.open("x", encoding="utf-8") as output:
                json.dump({"format": 1, "algorithm": "sha256", "files": files},
                          output, ensure_ascii=False, sort_keys=True, indent=2)
                output.write("\n")
            print(f"[BASELINE] {len(files)} regular file(s) recorded.")
            return 0
        before = load_manifest(manifest)
        after = inventory(root, manifest)
        added = sorted(after.keys() - before.keys())
        removed = sorted(before.keys() - after.keys())
        changed = sorted(k for k in before.keys() & after.keys() if before[k] != after[k])
        for label, items in (("ADDED", added), ("REMOVED", removed), ("CHANGED", changed)):
            for path in items:
                print(f"[{label}] {json.dumps(path, ensure_ascii=True)}")
        print(f"[SUMMARY] {len(added)} added | {len(removed)} removed | {len(changed)} changed")
        if added or removed or changed:
            return 1
        print("[OK] All recorded regular-file hashes match.")
        return 0
    except (OSError, ValueError) as error:
        print(f"[ERROR] {error}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(run())
