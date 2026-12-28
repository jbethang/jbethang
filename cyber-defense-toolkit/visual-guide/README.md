# Cybersecurity tool visual guides

**CH1N CY63R · Education and Purpose**

These are actual terminal sessions recorded during controlled local demonstrations. The WebGuard fixture is an HTTPS server on loopback only; the SOC sample is fictional log data. No external system was scanned or accessed. Use these tools only for educational purposes and authorized assessments.

## WebGuard Audit

[Watch / download the real terminal recording (MP4)](https://raw.githubusercontent.com/jbethang/jbethang/gh-pages/cyber-defense-toolkit/visual-guide/webguard-walkthrough.mp4)

### 1. Show help
![Actual WebGuard help output](webguard-01-help.jpg)

```bash
python3 webguard.py help
```

Help မှာ အသုံးပြုနိုင်တဲ့ options နဲ့ နမူနာ command တွေကို ကြည့်ပါ။

### 2. Perform an authorized audit
![Actual WebGuard loopback audit](webguard-02-audit.jpg)

```bash
python3 webguard.py https://your-authorized-site.example --authorized --output report.json
```

Replace the example with your authorized URL. The video uses a local HTTPS teaching fixture and its explicitly trusted CA certificate, not a live external target. Certificate verification remains enabled.

စစ်ဆေးခွင့်ရတဲ့ website URL နဲ့ command ကို run ပါ။ Video ထဲက local lab ဟာ ကိုယ်ပိုင် test certificate သုံးထားတာပါ။

### 3. Read the report
![Actual WebGuard report summary](webguard-03-report.jpg)

Check the verified TLS result, HTTP status and findings. A configuration warning is not proof of exploitability. Read the generated JSON locally or import it into [ShadowLens](https://jbethang.github.io/jbethang/shadowlens/).

JSON report ရလာရင် TLS, HTTP status နဲ့ ပြင်ဆင်သင့်တဲ့အချက်တွေကို စစ်ပါ။ Offline mode မှာ `python3 webguard.py review report.json` နဲ့ အရင် report ကို Internet မလိုဘဲ ပြန်ဖတ်နိုင်ပါတယ်။

[Full bilingual installation guide](../webguard-audit/README.md) · [Download ZIP](https://raw.githubusercontent.com/jbethang/jbethang/gh-pages/cyber-defense-toolkit/webguard-audit.zip)

## SOC Log Analyzer

[Watch / download the real terminal recording (MP4)](https://raw.githubusercontent.com/jbethang/jbethang/gh-pages/cyber-defense-toolkit/visual-guide/soc-walkthrough.mp4)

### 1. Show help
![Actual SOC help output](soc-01-help.jpg)

```bash
python3 soc_analyzer.py help
```

### 2. Analyze the included sample
![Actual SOC analysis on synthetic SSH events](soc-02-analysis.jpg)

```bash
python3 soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --utc-offset +08:00 --success-after-fail
```

The example shows repeated authentication failures and a success-after-fail advisory. These are signals to investigate, not proof of compromise.

နမူနာ login log ထဲက repeated failure နဲ့ နောက်ဆက်တွဲ success advisory ကို စစ်ကြည့်ပါ။

### 3. Export JSON
![Actual SOC JSON summary](soc-03-report.jpg)

```bash
python3 soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --utc-offset +08:00 --success-after-fail --json --output soc-report.json
```

Identifiers are pseudonymized by default. Save the report securely and import it into ShadowLens if desired.

[Full bilingual installation guide](../soc-log-analyzer/README.md) · [Download ZIP](https://raw.githubusercontent.com/jbethang/jbethang/gh-pages/cyber-defense-toolkit/soc-log-analyzer.zip)
