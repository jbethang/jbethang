# 🛡️ BugSentinel

**Bug bounty review toolkit | Developer: CH1N CY63R**

Single-target web security review, local software configuration checks, imported dependency audit findings, and Markdown/JSON reporting. Runs from the terminal without extra Python libraries.

> **Education and Purpose:** Only use this tool on systems you own or have explicit permission to assess. Follow your bug bounty program's scope. BugSentinel does not exploit vulnerabilities, bypass authentication, or prove exploitability. A clean report does not guarantee security.

## Download
- [Get BugSentinel ZIP](https://raw.githubusercontent.com/jbethang/jbethang/main/security-tools/bug-sentinel/bug-sentinel.zip)
- [Visual guide](guide/README.md)

## Install / တပ်ဆင်နည်း

**Kali Linux / Ubuntu:** Open Terminal and check Python. If it is missing, install Python first.

```bash
python3 --version
sudo apt update
sudo apt install python3 unzip
unzip bug-sentinel.zip
cd bug-sentinel
python3 bugsentinel.py help
```

**macOS:** Use Terminal; install Python 3 from [python.org](https://www.python.org/downloads/) if needed (or use your existing Python 3). Open the downloaded ZIP, then enter the extracted folder.

```bash
cd ~/Downloads/bug-sentinel
python3 bugsentinel.py help
```

**Windows:** Install Python 3 from [python.org](https://www.python.org/downloads/) if needed, extract the ZIP, and open PowerShell in the folder.

```powershell
py -3 bugsentinel.py help
```

Python 3.10+ recommended. Use `py -3` in place of `python3` on Windows. No API key, account, or pip installation is needed for BugSentinel.

## မြန်မာလို အသုံးပြုနည်း

အရင်ဆုံး ZIP ကို ဖြည်ပြီး Terminal ထဲက tool folder ကို ဝင်လိုက်ပါ။ `python3 bugsentinel.py help` လို့ ရိုက်ရင် command တွေကို မြင်ရပါမယ်။

### 1. Offline စမ်းကြည့်မယ်

```bash
python3 bugsentinel.py review --case "My lab" --config examples/config.json --dependency-report examples/dependency-audit.json
```

ဒါက သင်ခန်းစာအတွက် ဖန်တီးထားတဲ့ နမူနာ data ကို သုံးတာပါ။ တကယ့် website ကို ချိတ်ဆက်တာ မဟုတ်ပါဘူး။ Report ထဲမှာ debug mode၊ insecure cookie setting နဲ့ နမူနာ dependency advisory တို့ ပါလာပါမယ်။

### 2. ခွင့်ပြုထားတဲ့ website ကို စစ်မယ်

```bash
python3 bugsentinel.py web --help
python3 bugsentinel.py web https://your-authorized-site.example --authorized --output web.json
```

နမူနာ URL ကို ကိုယ်ပိုင် website သို့မဟုတ် စစ်ခွင့်ရထားတဲ့ website နဲ့ အစားထိုးပါ။ HTTPS certificate၊ TLS နဲ့ response header / cookie policy ကို read-only စစ်တာပါ။ Website အတွင်းကို exploit လုပ်တာ မဟုတ်ပါဘူး။ Network ချိတ်ထားဖို့ လိုပါတယ်။

### 3. Software review အတွက် report စုမယ်

ကိုယ့် application က configuration အခြေအနေကို `examples/config.json` နမူနာအတိုင်း boolean (true/false) နဲ့ local ဖိုင်တစ်ခုထဲ ထည့်ပါ။ ကိုယ်စစ်ထားတဲ့ pip-audit JSON သို့မဟုတ် npm audit JSON ရှိရင် ထပ်ပေါင်းလို့ရပါတယ်။ BugSentinel က advisory database ကို ကိုယ်တိုင် မရှာပါဘူး။ ထည့်ပေးတဲ့ report ကိုပဲ offline ပြန်စစ်ပါတယ်။

```bash
python3 bugsentinel.py review --case "My project" --web-report web.json --config examples/config.json --json findings.json --markdown findings.md
```

နမူနာ config ကို အစစ်အမှန် project ရဲ့ ကိုယ်စစ်ထားတဲ့ local snapshot နဲ့ အစားထိုးပါ။ JSON ကို ဆက်လက်သုံးနိုင်ပြီး Markdown ကို report အဖြစ် တည်းဖြတ်လို့ရပါတယ်။ ပြီးသား output ဖိုင်ကို မဖျက်ဘဲ နာမည်အသစ်ပေးပါ။

## English walkthrough

1. Start with `python3 bugsentinel.py help`. Try the synthetic example first; it works completely offline.
2. For an authorized website, use `web` with the single exact in-scope URL and `--authorized`. WebGuard checks verified HTTPS/TLS and security response headers without following redirects or reading page bodies.
3. For software, describe the settings you have actually checked in a local JSON snapshot. The included example lists supported boolean fields. You may also import an existing local pip-audit or npm-audit JSON report. The tool does not independently discover installed dependencies or consult a live vulnerability database.
4. Combine the input files with `review` and write a new JSON and/or Markdown report. Review the evidence and validate the actual impact before submitting a bug bounty report. No finding is automatically submitted anywhere.

## Scope and limits

- Network mode: one eligible, explicit URL; default verified HTTPS, no authentication bypass, crawling, payload injection, or exploitation.
- Offline mode: selected local configuration and existing audit files only. No network requests.
- Findings describe observations and recommended fixes, not verified vulnerabilities or severity claims.
- Keep real target reports private; only the fictional examples are suitable for public sharing.
- `python3 bugsentinel.py review --help` and `python3 bugsentinel.py web --help` show all options.

## Tests
```bash
python3 -m unittest discover -s tests -v
```

The tests include synthetic local configurations, local dependency reports, report export, invalid input, TLS validation on loopback, and offline review. See the Actions tab for OS-specific CI results.
