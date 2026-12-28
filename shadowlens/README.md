# SHADOWLENS
**Ethical Pentest Workspace** · Developer: **CH1N CY63R**

ShadowLens is an offline, browser-based assessment workspace. The opening ninja animation leads to a dark exploration graph showing scope, assets, evidence, findings and retests. It imports reports from WebGuard Audit and SOC Log Analyzer. It also lets you enter scoped assets, manual test tasks and findings, review them, mark retests, and export a JSON or Markdown assessment report.

## Education and Purpose
For educational purposes and authorized security assessments only. Test only systems you own or have explicit permission to assess. ShadowLens does not execute exploits, scan targets automatically, capture credentials, or contact any target. It organizes results produced during an approved assessment. Findings are review signals, not automatically confirmed vulnerabilities. Imported risk reports include suggested severity, evidence, conditional impact, remediation, and an explicit validation status. No exploitability claim is made without independent authorized validation.

## Visual guide

[Actual screenshots and screen recording](https://github.com/jbethang/jbethang/tree/gh-pages/shadowlens/guide) — သုံးနည်းကို screen recording နဲ့ ပုံတွေမှာ ကြည့်နိုင်ပါတယ်။

## English · Install and use

### Kali Linux / Ubuntu / Debian
Download `shadowlens.zip`, open Terminal where you saved it, and run:

```bash
sudo apt update
sudo apt install python3 unzip
unzip shadowlens.zip
cd shadowlens
python3 shadowlens.py help
python3 shadowlens.py
```

You can also open `index.html` directly in a modern browser. No Python packages or server are needed for the dashboard.

### macOS
Open Terminal in the downloads folder:
```bash
unzip shadowlens.zip
cd shadowlens
python3 shadowlens.py
```
If Python is absent, double-click `index.html` instead. The launcher is optional.

### Windows
Open PowerShell in the downloads folder:
```powershell
Expand-Archive -LiteralPath .\shadowlens.zip -DestinationPath .
Set-Location .\shadowlens
py -3 shadowlens.py
```
Or open `index.html` directly. On Android/iPad, extract the ZIP and use a browser that can open the local file, or use the public synthetic demo. The local launcher is for computers.

## Using ShadowLens
1. Start with the fictional demo. Click the graph cards to inspect their relationships. The +/− buttons zoom and drag pans the graph.
2. Choose **New engagement** and enter written scope and permission. Add a target only when it is authorized.
3. Add test tasks and evidence. Start an authorized WebGuard or SOC analysis in your terminal. Both Python tools are included in the `tools/` folder; use their built-in help. Choose **Import report** and select a JSON export. Try the included synthetic demo reports before using real records.
4. Review **Findings**, queue a retest when remediation is ready, and only mark resolved once you have verified it.
5. Download a local JSON or Markdown report before closing the page. No session persistence or network upload; no external dependencies. Real evidence is sensitive; use the downloaded offline copy.

### Included real security tools

```bash
python3 tools/webguard.py help
python3 tools/webguard.py https://your-authorized-site.example --authorized --output webguard-report.json
python3 tools/soc_analyzer.py help
python3 tools/soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --success-after-fail --json --output soc-report.json
```

For offline review of a saved WebGuard report: `python3 tools/webguard.py review webguard-report.json`. Use your authorized target in place of the placeholder. The SSH sample is fictional; import the exported JSON to ShadowLens.

## မြန်မာဘာသာ · Install Guide
ShadowLens ကို ဖွင့်လိုက်တာနဲ့ Ninja Animation လေး ပေါ်ပြီး Pentest Dashboard ဝင်ပါမယ်။ Graph မှာ ခွင့်ပြုထားတဲ့ asset၊ evidence၊ တွေ့ရှိချက်နဲ့ retest တွေကို တစ်ခုနှင့်တစ်ခု ချိတ်ကြည့်နိုင်ပါတယ်။

**Education and Purpose** — သင်ယူလေ့ကျင့်ရေးနဲ့ ခွင့်ပြုချက်ရထားတဲ့ Security Assessment အတွက်ပဲ သုံးပါ။ ခွင့်ပြုချက်မရထားတဲ့ စနစ်ကို မစစ်ပါနဲ့။ ဒီ dashboard က အလိုအလျောက် exploit မလုပ်ပါဘူး။

### Kali Linux / Ubuntu / Debian
ZIP ကို download လုပ်ပြီး Terminal မှာ အောက်က command တွေကို တစ်ကြောင်းချင်း ရိုက်ပါ။
```bash
sudo apt update
sudo apt install python3 unzip
unzip shadowlens.zip
cd shadowlens
python3 shadowlens.py help
python3 shadowlens.py
```

### macOS
```bash
unzip shadowlens.zip
cd shadowlens
python3 shadowlens.py
```
Python မရှိရင် `index.html` ကို double-click လုပ်ပြီး browser နဲ့ ဖွင့်နိုင်ပါတယ်။

### Windows
PowerShell မှာ ဒီ command တွေကို သုံးပါ။
```powershell
Expand-Archive -LiteralPath .\shadowlens.zip -DestinationPath .
Set-Location .\shadowlens
py -3 shadowlens.py
```
Python မရှိရင် HTML ဖိုင်ကို browser နဲ့ ဖွင့်ပါ။

### အသုံးပြုပုံ
- ပထမဆုံး demo ကို ကြည့်ပြီး graph node တွေ နှိပ်စမ်းပါ။ +/− က zoom လုပ်ဖို့ပါ။
- **New engagement** ထဲမှာ စစ်ခွင့်ရထားတဲ့ scope နဲ့ asset ကို ထည့်ပါ။
- WebGuard နဲ့ SOC Log Analyzer ရဲ့ JSON report ကို **Import report** ကနေ ထည့်ပါ။ Help & tools ထဲမှာ နမူနာ command တွေ ရှိပါတယ်။
- Findings ကို စစ်ကြည့်၊ ပြင်ဆင်ပြီးရင် Retest လုပ်ပြီးမှ Resolved သတ်မှတ်ပါ။
- နောက်ဆုံး **Report** ထဲက JSON / Markdown ကို ဒေါင်းထားပါ။ Page ပိတ်ရင် session data မသိမ်းပါဘူး။ အချက်အလက်အစစ်တွေကို public preview ထက် offline copy မှာပဲ သုံးပါ။

## Tests
`node tests/test_model.js` checks report parsing, scope/asset relationships, limits, identifier minimization and rejection of invalid input. `python3 shadowlens.py --path` confirms the launcher. Optional browser test: install Python Playwright and its Chromium browser, then run `python3 tests/test_ui.py`. The browser test records the real UI with fictional samples only, producing guide screenshots/video.

Developer: **CH1N CY63R**
