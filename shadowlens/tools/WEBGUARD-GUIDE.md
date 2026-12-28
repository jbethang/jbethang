# WebGuard Audit

**[Screen recording and screenshot guide / ပုံနဲ့ဗီဒီယို လမ်းညွှန်](https://github.com/jbethang/jbethang/blob/gh-pages/cyber-defense-toolkit/visual-guide/README.md#webguard-audit)**

**HTTPS & security header configuration review**

[English](#english) · [မြန်မာ](#မြန်မာဘာသာ)

A small, read-only Python tool for website owners and authorized security testers. It checks one URL at a time, validates TLS using the trusted CA store, and explains the HTTP response headers that need attention. It never bypasses certificate verification, follows redirects, runs exploits, reads response bodies, or saves cookie values.

## English

### Getting started

You need Python 3.9 or newer. The tool uses Python's standard library, so there is nothing to install with pip. Download the ZIP from the release folder and extract it. The examples below use `your-site.example` as a placeholder. Replace it with a website you own or have explicit permission to review.

### Kali Linux (recommended)

Open Terminal. If Python or unzip is missing:

```bash
sudo apt update
sudo apt install python3 unzip
```

Then extract the downloaded ZIP and open the folder:

```bash
unzip webguard-audit.zip
cd webguard-audit
python3 --version
python3 webguard.py help
```

Now run the review on an authorized URL:

```bash
python3 webguard.py https://your-site.example --authorized
```

### Ubuntu / Debian

```bash
sudo apt update
sudo apt install python3 unzip
unzip webguard-audit.zip
cd webguard-audit
python3 webguard.py --help
```

### macOS

Check `python3 --version`. Install Python 3 from [python.org](https://www.python.org/downloads/macos/) if needed; if you already use Homebrew, `brew install python` is another option.

```bash
unzip webguard-audit.zip
cd webguard-audit
python3 webguard.py help
```

### Windows 10 / 11

Install Python 3 from [python.org](https://www.python.org/downloads/windows/) if needed. Open PowerShell in the download folder:

```powershell
Expand-Archive -LiteralPath .\webguard-audit.zip -DestinationPath .
Set-Location .\webguard-audit
py -3 --version
py -3 webguard.py help
py -3 webguard.py https://your-site.example --authorized
```

If your installation uses `python` instead of `py -3`, use that command.

### What the results mean

- **PASS**: a recognizable control was observed; it is not proof that the whole site is secure.
- **INFO**: something worth reviewing, or a check that can't be resolved from this response alone.
- **WARNING**: a configuration consideration. Check the purpose of the route before changing production settings.
- **FAIL**: connection or certificate validation failed. No request is made with an invalid certificate.
- TLS shows the negotiated protocol, cipher and days remaining. It does not enumerate all protocols or ciphers enabled on the server.
- Headers include HSTS, CSP (including report-only), framing, nosniff, referrer and permissions policy, plus aggregate cookie flags and server disclosure. No cookie strings, header values, or redirect destinations are exported. A redirect is observed but not followed.

### Save & compare

```bash
python3 webguard.py https://your-site.example --authorized --output baseline.json
python3 webguard.py https://your-site.example --authorized --baseline baseline.json --output after.json
python3 webguard.py https://your-site.example --authorized --json --fail-on warning
```

The baseline must describe the exact same URL and both runs must receive an HTTP response. The tool compares finding levels, not all details of the server. Report files must be new filenames, so it won't replace existing files. Exit codes: 0 = no findings at the selected severity, 1 = one or more findings at that severity, 2 = input or configuration error. The default failure threshold is FAIL, but `--fail-on warning` lets you use it as a cautious CI check.

### More options

```bash
python3 webguard.py --help
python3 webguard.py -h
python3 webguard.py help
python3 webguard.py https://your-site.example --authorized --timeout 10
python3 webguard.py http://your-site.example --authorized --allow-http
```

The HTTP option is for checking whether your own endpoint redirects to HTTPS. Don't include credentials, session tokens, queries or URL fragments. For a private authorized CA use `--ca-file /path/to/ca.pem`; this does not disable hostname or certificate checks.

### Online / offline mode

For a remote authorized website the audit needs a connection to that website. A local HTTPS lab is also supported without Internet access. After a JSON report is saved, read or compare it offline:

```bash
python3 webguard.py review report.json
python3 webguard.py review after.json --baseline baseline.json
python3 webguard.py review --help
```

Review mode never contacts the target.

### Online / Offline Mode (မြန်မာ)
Remote website ကို စစ်တဲ့အခါ connection လိုပါတယ်။ ကိုယ့်စက်ထဲက local test server ကိုတော့ Internet မလိုဘဲ စစ်နိုင်ပါတယ်။ သိမ်းထားပြီးသား JSON report ကို `review` command နဲ့ အင်တာနက်မလိုဘဲ ပြန်ဖတ်နိုင်ပါတယ်။

### Test locally

```bash
python3 -m unittest discover -s tests -v
```

On Windows use `py -3 -m unittest discover -s tests -v`. Tests use a loopback server, synthetic headers and, when the OpenSSL CLI is available, a temporary synthetic TLS certificate. They don't contact any third-party target.

## မြန်မာဘာသာ

### အရင်ဆုံး

ဒီ tool က ကိုယ်ပိုင် website ဒါမှမဟုတ် စစ်ဆေးခွင့် ရထားတဲ့ website တစ်ခုရဲ့ HTTPS နဲ့ HTTP security headers တွေကို စစ်ပေးတာပါ။ Website ထဲကို exploit လုပ်တာ၊ ဖိုင်ပြောင်းတာ၊ cookie value သိမ်းတာ မရှိပါဘူး။ Python 3.9 နဲ့အထက် ရှိရင် အပို package မလိုပါဘူး။

### ၁။ Kali Linux

Terminal ဖွင့်ပြီး Python နဲ့ unzip မရှိရင် အရင်ထည့်ပါ။

```bash
sudo apt update
sudo apt install python3 unzip
```

ZIP ဖိုင် ဒေါင်းပြီးရင် အောက်ကအတိုင်း လုပ်ပါ။

```bash
unzip webguard-audit.zip
cd webguard-audit
python3 --version
python3 webguard.py help
```

Help ပေါ်လာရင် ကိုယ်ပိုင် website URL နဲ့ စမ်းကြည့်ပါ။

```bash
python3 webguard.py https://your-site.example --authorized
```

`your-site.example` ကို ကိုယ်စစ်ဆေးခွင့်ရထားတဲ့ domain နဲ့ အစားထိုးပါ။

### ၂။ Ubuntu / Debian

```bash
sudo apt update
sudo apt install python3 unzip
unzip webguard-audit.zip
cd webguard-audit
python3 webguard.py --help
```

### ၃။ macOS

Terminal မှာ `python3 --version` လို့ ရိုက်ကြည့်ပါ။ Python မရှိသေးရင် [Python website](https://www.python.org/downloads/macos/) ကနေ install လုပ်နိုင်ပါတယ်။ Homebrew ရှိပြီးသားဆိုရင် `brew install python` လည်း သုံးနိုင်ပါတယ်။

```bash
unzip webguard-audit.zip
cd webguard-audit
python3 webguard.py help
```

### ၄။ Windows 10 / 11

Python မရှိသေးရင် [Python website](https://www.python.org/downloads/windows/) မှာ ထည့်ပါ။ ပြီးရင် PowerShell ဖွင့်ပြီး ZIP ရှိတဲ့ folder မှာ အောက်က command တွေကို တစ်ကြောင်းချင်း ရိုက်ပါ။

```powershell
Expand-Archive -LiteralPath .\webguard-audit.zip -DestinationPath .
Set-Location .\webguard-audit
py -3 --version
py -3 webguard.py help
py -3 webguard.py https://your-site.example --authorized
```

`py -3` မရှိပေမယ့် `python` အလုပ်လုပ်ရင် အဲဒီ command လေး အစားထိုးသုံးပါ။

### Result ကို ဘယ်လိုဖတ်မလဲ

- **PASS** ဆိုရင် စစ်ထားတဲ့ security control တစ်ခုကို တွေ့တာပါ။ Website တစ်ခုလုံး လုံခြုံတယ်လို့ မဆိုလိုပါဘူး။
- **INFO** ဆိုရင် ဆက်စစ်ကြည့်ဖို့ အချက်အလက် ရှိတာပါ။
- **WARNING** ဆိုရင် လိုအပ်နိုင်တဲ့ ပြင်ဆင်ချက်ကို ဖော်ပြတာပါ။ ကိုယ့် website အတွက် တကယ်လိုအပ်လား အရင်စဉ်းစားပါ။
- **FAIL** ဆိုရင် ချိတ်ဆက်မှု သို့မဟုတ် certificate verification မအောင်တာပါ။ Certificate မမှန်ရင် ကျော်မသွားပါဘူး။

### Report သိမ်းပြီး နောက်တစ်ကြိမ် နှိုင်းကြည့်မယ်

```bash
python3 webguard.py https://your-site.example --authorized --output baseline.json
python3 webguard.py https://your-site.example --authorized --baseline baseline.json --output after.json
python3 webguard.py https://your-site.example --authorized --json --fail-on warning
```

ပထမ report နဲ့ နောက် report ကို URL တူတူသုံးပြီး နှိုင်းကြည့်နိုင်ပါတယ်။ အရင်ဖိုင်ကို overwrite မလုပ်ပါဘူး။ Warning လာတာနဲ့ အားနည်းချက် အတည်ပြုပြီးပြီလို့ မယူဆဘဲ website ရဲ့ context ကို ထပ်စစ်ပါ။

**Help ခေါ်ချင်ရင်** `python3 webguard.py help`၊ `python3 webguard.py -h` ဒါမှမဟုတ် `python3 webguard.py --help` ကို သုံးပါ။

**စမ်းသပ်မှု**: `python3 -m unittest discover -s tests -v` ။ Windows မှာ `py -3` နဲ့ အစားထိုးနိုင်ပါတယ်။ စမ်းသပ်ချက်တွေက ကိုယ့်ကွန်ပျူတာတွင်း synthetic server ကိုပဲ သုံးပါတယ်။

### References

- [OWASP HTTP Security Headers Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/HTTP_Headers_Cheat_Sheet.html)
- [Python TLS certificate validation](https://docs.python.org/3/library/ssl.html)
- [Python HTTP client](https://docs.python.org/3/library/http.client.html)

This is a configuration-audit aid, not a penetration test or compliance certification. Review only assets you are authorized to examine.
