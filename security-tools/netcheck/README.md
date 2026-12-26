# NetCheck 🛡️
**CH1N CY63R · Single-host network security health check · v1.0.0**

Check DNS resolution, the negotiated TLS version and cipher, verified HTTPS certificate expiry, and renewal warnings for a hostname or IP you own or have permission to inspect. Python standard library only; no root or admin required.

[Download ZIP](https://github.com/jbethang/jbethang/raw/refs/heads/main/security-tools/netcheck/netcheck-v1.0.0.zip) · [Python source](netcheck.py) · [Tests](test_netcheck.py)

## Kali Linux and macOS
Install Python 3.9+ if needed from your system package manager or [python.org](https://www.python.org/downloads/). Download the ZIP, then in Terminal:
```sh
unzip netcheck-v1.0.0.zip
cd netcheck
python3 netcheck.py --help
python3 netcheck.py localhost --dns-only
```

## Windows
Install Python 3.9+ from [python.org](https://www.python.org/downloads/), then use PowerShell:
```powershell
Expand-Archive netcheck-v1.0.0.zip -DestinationPath .
cd netcheck
py -3 netcheck.py --help
py -3 netcheck.py localhost --dns-only
```

## Android phone and tablet (Termux)
This is a Python CLI, not a standalone APK. On Android 7 or newer, install Termux from its [official installation guide](https://github.com/termux/termux-app#installation) (F-Droid source recommended; do not mix APK sources). Open Termux and run:
```sh
pkg update
pkg install python curl unzip
curl -fL 'https://github.com/jbethang/jbethang/raw/refs/heads/main/security-tools/netcheck/netcheck-v1.0.0.zip' -o netcheck-v1.0.0.zip
unzip netcheck-v1.0.0.zip
cd netcheck
python netcheck.py localhost --dns-only
```

## Authorized health check
Substitute your actual authorized HTTPS hostname for `your-domain.example`.
```sh
python3 netcheck.py your-domain.example
python3 netcheck.py your-domain.example --json
```
On Android use `python`; Windows uses `py -3` in place of `python3`.

A normal HTTPS handshake on port 443 validates the server certificate and hostname. A certificate expiring in fewer than 30 days generates a warning. Output includes DNS addresses and the connected service's negotiated TLS metadata. Exit codes: 0 OK, 1 expiry warning, 2 error. No scanning of IP ranges, no authentication attempts, no exploit payloads, no MITM or bypass. DNS uses the operating system resolver; TCP/TLS timeouts do not control the system DNS resolver. Results are not a comprehensive security audit.

## Tests
```sh
python3 -m unittest -v
```
Windows: `py -3 -m unittest -v`. Termux: `python -m unittest -v`.
Unit tests exercise validation, local DNS and simulated TLS outcomes. CI targets Ubuntu, macOS and Windows. Android compatibility is through Termux and has not been verified on a physical tablet.

## မြန်မာလို
ကိုယ်ပိုင် domain ရဲ့ DNS ဖြေရှင်းမှု၊ HTTPS certificate မှန်ကန်မှု၊ TLS version နဲ့ သက်တမ်းကုန်မည့်ရက် စစ်ဆေးနိုင်ပါတယ်။ ကိုယ်ပိုင်စနစ် သို့မဟုတ် ခွင့်ပြုထားသည့် စနစ်များမှာသာ သုံးပါ။
