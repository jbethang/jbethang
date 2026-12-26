# SHA-256 Guard 🛡️

**CH1N CY63R | Local File Integrity Monitor v1.0.0**

A lightweight defensive security CLI for **Kali Linux, macOS and Windows**. Create a known-good snapshot, then detect added, deleted or modified regular files using SHA-256. No network calls, external packages or administrator access required.

[Download ZIP](https://github.com/jbethang/jbethang/raw/refs/heads/main/security-tools/sha256-guard/sha256-guard-v1.0.0.zip) · [Source](guard.py) · [Tests](test_guard.py)

## Installation

Requires Python 3.9 or newer. You can install Python from [python.org](https://www.python.org/downloads/) if needed.

**Kali Linux / macOS** (Terminal)
```sh
python3 --version
unzip sha256-guard-v1.0.0.zip
cd sha256-guard
python3 guard.py --help
```

**Windows** (PowerShell)
```powershell
py -3 --version
Expand-Archive sha256-guard-v1.0.0.zip -DestinationPath .
cd sha256-guard
py -3 guard.py --help
```

## Use

Choose a folder you own. Create the baseline only when you know its contents are trustworthy. Keep the manifest somewhere separate and protected.

Kali / macOS:
```sh
mkdir -p demo
printf 'hello\n' > demo/example.txt
python3 guard.py init demo --manifest baseline.json
python3 guard.py check demo --manifest baseline.json
printf 'changed\n' > demo/example.txt
python3 guard.py check demo --manifest baseline.json
```

Windows PowerShell:
```powershell
New-Item -ItemType Directory -Path demo
Set-Content demo/example.txt hello
py -3 guard.py init demo --manifest baseline.json
py -3 guard.py check demo --manifest baseline.json
Set-Content demo/example.txt changed
py -3 guard.py check demo --manifest baseline.json
```

Expected output after changing the demo file:
```
[CHANGED] "example.txt"
[SUMMARY] 0 added | 0 removed | 1 changed
```

Exit codes: **0** clean or baseline created, **1** changes detected, **2** error. A baseline cannot be silently overwritten; choose a new filename to create a fresh trusted baseline.

## Tests

```sh
python3 -m unittest -v
```

On Windows use `py -3 -m unittest -v`. Automated CI tests the same code on Ubuntu Linux, macOS and Windows.

## Scope & limitations

Use only on systems and folders you own or are authorized to inspect. Files are read locally, never transmitted or modified by the scanner. Symlinks and special files are skipped; permissions, metadata, and symlink changes are not monitored. This is a point-in-time checksum tool, not real-time anti-malware. Files may change during a scan. Hashes are not signed: an attacker who modifies the baseline can invalidate trust. Keep the manifest protected and do not publish real filenames or hashes unless intended.

## မြန်မာလို အတိုချုံး

ကိုယ့်စက်ထဲက ဖိုင်တွေကို မူလ SHA-256 တန်ဖိုးနဲ့ နှိုင်းယှဉ်ပြီး ပြောင်းလဲမှု၊ ဖိုင်အသစ်၊ ဖျက်ထားတဲ့ဖိုင်တွေကို စစ်ဆေးနိုင်ပါတယ်။ Internet မလိုပါ။ `init` နဲ့ baseline ထုတ်ပြီး `check` နဲ့ ပြန်စစ်ပါ။
