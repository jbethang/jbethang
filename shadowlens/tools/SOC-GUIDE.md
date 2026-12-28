# SOC Log Analyzer

**[Screen recording and screenshot guide / ပုံနဲ့ဗီဒီယို လမ်းညွှန်](https://github.com/jbethang/jbethang/blob/gh-pages/cyber-defense-toolkit/visual-guide/README.md#soc-log-analyzer)**

**Offline authentication-log triage**

[English guide](#english) | [မြန်မာလမ်းညွှန်](#မြန်မာဘာသာ)

A small Python CLI for reviewing authentication logs on systems you own or are authorized to investigate. It looks for repeated failed sign-ins from one IP address and, optionally, a successful sign-in to the same account after several failures. It reads files locally and never sends anything over the internet.

## English

### Requirements

Python **3.9 or newer**. No pip packages, API key, account or internet connection is required to run the analyzer. Download the source ZIP, then extract it and open a terminal in that folder.

### 1. Kali Linux (recommended)

If Python or ZIP support is missing:

```bash
sudo apt update
sudo apt install python3 unzip
```

Download the source ZIP and open the extracted folder:

```bash
unzip soc-log-analyzer.zip
cd soc-log-analyzer
python3 --version
python3 soc_analyzer.py --help
```

Try the included synthetic sample first:

```bash
python3 soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --utc-offset +08:00 --success-after-fail
```

The sample produces two advisories: repeated failures and a subsequent successful login.

### 2. Ubuntu / Debian

```bash
sudo apt update
sudo apt install python3 unzip
unzip soc-log-analyzer.zip
cd soc-log-analyzer
python3 soc_analyzer.py --help
```

### 3. macOS

Install Python 3 from [python.org](https://www.python.org/downloads/macos/) if `python3 --version` reports an old version or is unavailable. If you already have Homebrew, `brew install python` is another option.

```bash
unzip soc-log-analyzer.zip
cd soc-log-analyzer
python3 --version
python3 soc_analyzer.py --help
```

The analyzer works on a Mac with exported Linux SSH or Windows Security records. Direct parsing of macOS unified authentication logs is **not** implemented.

### 4. Windows 10 / 11

Install Python from [python.org](https://www.python.org/downloads/windows/) if needed. In PowerShell:

```powershell
Expand-Archive -LiteralPath .\soc-log-analyzer.zip -DestinationPath .
Set-Location .\soc-log-analyzer
py -3 --version
py -3 soc_analyzer.py --help
py -3 soc_analyzer.py examples/windows-sample.csv --format windows-csv --success-after-fail
```

If your installation uses `python` instead of `py -3`, replace the command prefix accordingly.

### Review your own Linux SSH records

For systems with `/var/log/auth.log`, copy just the relevant rotated or current log into a private working directory using your normal approved access procedure. For example, on your own account in an empty private directory:

```bash
umask 077
sudo cat /var/log/auth.log > auth-local.log
python3 soc_analyzer.py auth-local.log --format linux-ssh --year 2026 --utc-offset +08:00 --window 5 --threshold 5 --success-after-fail --json --output report.json
```

On machines where SSH is logged only to systemd's journal, export the relevant time range with an approved account. Service names may differ:

```bash
umask 077
sudo journalctl -u ssh --since "24 hours ago" -o short-iso --no-pager > ssh-local.log
python3 soc_analyzer.py ssh-local.log --format linux-ssh --success-after-fail
```

Use the log's actual year and offset. Classic syslog dates don't contain a year or zone; if the file crosses New Year or daylight-saving changes, split by time range and use the corresponding offset. ISO timestamps with explicit zones are handled automatically.

### Export your own Windows Security events

Use a PowerShell session authorized to read the Security log. The script below exports **only** selected timestamps, event IDs, IP addresses and account names for logon events 4624/4625 from the last 24 hours. It does not retrieve passwords. Keep the CSV private.

```powershell
Get-WinEvent -FilterHashtable @{LogName='Security'; Id=4624,4625; StartTime=(Get-Date).AddDays(-1)} |
  ForEach-Object {
    $x = [xml]$_.ToXml()
    $data = @{}
    foreach ($d in $x.Event.EventData.Data) { $data[$d.Name] = $d.'#text' }
    [PSCustomObject]@{
      TimeCreated = $_.TimeCreated.ToUniversalTime().ToString('o')
      Id = $_.Id
      IpAddress = $data['IpAddress']
      TargetUserName = $data['TargetUserName']
    }
  } | Export-Csv -LiteralPath .\security-local.csv -NoTypeInformation -Encoding UTF8
py -3 soc_analyzer.py security-local.csv --format windows-csv --window 5 --threshold 5 --success-after-fail --json --output report.json
```

Windows XML support accepts a single Windows event or an `<Events>` document containing event elements with their usual event namespace. To export a small recent XML sample:

```powershell
$events = Get-WinEvent -FilterHashtable @{LogName='Security'; Id=4624,4625; StartTime=(Get-Date).AddDays(-1)} -MaxEvents 1000
@('<Events>') + @($events | ForEach-Object { $_.ToXml() }) + @('</Events>') |
  Set-Content -LiteralPath .\security-local.xml -Encoding UTF8
py -3 soc_analyzer.py security-local.xml --format windows-xml --success-after-fail
```

If your native log export contains a localized Message column rather than structured data, use the CSV command above. The tool does not parse binary EVTX directly. Some events have no source IP; these are counted but excluded from source-based findings.

### Useful options

| Option | Meaning |
|---|---|
| `--format linux-ssh\|windows-csv\|windows-xml` | Required input format |
| `--window 5` | Rolling window in minutes (1–1440) |
| `--threshold 5` | Number of failures required |
| `--success-after-fail` | Look for a strictly later success for the same source and account |
| `--year 2026` | Year for classic syslog records lacking a year |
| `--utc-offset +08:00` | Timezone for records without an explicit zone (default UTC) |
| `--json` | Machine-readable JSON |
| `--output report.json` | Create a new local report; never overwrite existing files |
| `--show-identifiers` | Explicitly include IP/account names in reports; default redacts them |
| `--fail-on-alert` | Exit 1 for advisory findings; otherwise normal reports exit 0 |

Input or output errors exit 2.

### How to read the report

- **Repeated failures:** one advisory per source/platform, showing the largest number of failures fitting within the rolling window (inclusive boundaries).
- **Success after failures:** the same source and account had at least the chosen threshold of preceding failures within the window, then a success. The event may have been normal, such as a corrected password.
- **Parsing counts:** unsupported/missing-IP/malformed events are visible. A report with no findings does not establish that a system is secure.
- **Privacy:** default report-scoped labels use randomly keyed HMAC pseudonyms, so labels are consistent inside one report but are not designed for cross-report correlation. No raw log lines or account passwords are included. The input still contains sensitive records; never commit it to a public repository. Files are created exclusively with restrictive POSIX permissions when supported; on Windows, use a private directory with appropriate ACLs.
- **Scope:** SSH password/public key/keyboard-interactive/none Failed/Accepted messages; Windows 4624/4625 with an IP. UTC timestamps, IPv4/IPv6, UTF-8 and UTF-16 BOM. Reads one local file up to 64 MiB. Split larger logs into bounded time ranges, allowing overlap of the selected window across chunks.

This is an initial triage aid: not a SIEM, intrusion detection system, vulnerability scanner, or proof of compromise. NAT/shared proxies, service accounts, clock skew, duplicate logs and incomplete auditing affect findings. Review events in the original log using authorized tools. No automated blocking occurs. Direct macOS unified logs, Linux PAM-only/sudo logs, EVTX, compressed logs and unsupported authentication services are outside this release.

### Tests

```bash
python3 -m unittest discover -s tests -v
```

On Windows, use `py -3 -m unittest discover -s tests -v`. The suite uses synthetic documentation-range IPs and exercises parsers, rolling windows, redaction, error handling, and CLI output. The release was executed on Linux; Windows and macOS commands are provided for compatible Python installations but the native OS export commands were not executed here.

---

## မြန်မာဘာသာ

SOC Log Analyzer က ကိုယ်ပိုင်စနစ်၊ ဒါမှမဟုတ် စစ်ဆေးခွင့်ရထားတဲ့ စနစ်တွေရဲ့ authentication log ဖိုင်တွေကို အင်တာနက်မသုံးဘဲ စစ်ကြည့်ပေးတဲ့ Python tool တစ်ခုပါ။ IP တစ်ခုတည်းက အကြိမ်ကြိမ် login မအောင်မြင်တာနဲ့ အဲဒီအကောင့်ထဲကို နောက်ပိုင်း ဝင်လို့ရသွားတာမျိုးကို သတိပေးချက်ထုတ်ပေးပါတယ်။ ဒီသတိပေးချက်တွေက ထပ်စစ်သင့်တဲ့အချက်တွေဖြစ်ပြီး hack ခံထားရတယ်လို့ တန်းပြီး အတည်ပြုလို့မရပါဘူး။

**လိုအပ်ချက်:** Python 3.9 နဲ့အထက်။ API key၊ pip package၊ အင်တာနက် ဆက်သွယ်မှု မလိုပါဘူး။ Source ZIP ကို download လုပ်ပြီး ဖြည်ထားတဲ့ folder ထဲမှာ Terminal ဖွင့်ပါ။

### ၁။ Kali Linux

Python 3 နဲ့ unzip မရှိသေးရင် Terminal မှာ အောက်ပါ command တွေကို တစ်ကြောင်းချင်း ရိုက်ပါ။

```bash
sudo apt update
sudo apt install python3 unzip
unzip soc-log-analyzer.zip
cd soc-log-analyzer
python3 --version
python3 soc_analyzer.py --help
```

အရင်ဆုံး ပါလာတဲ့ နမူနာ log နဲ့ စမ်းကြည့်ပါ။ နမူနာမှာ သုံးထားတဲ့ IP တွေက လက်တွေ့စနစ်မဟုတ်ဘဲ စမ်းသပ်ရန် သီးသန့်သတ်မှတ်ထားတဲ့ IP တွေပါ။

```bash
python3 soc_analyzer.py examples/ssh-sample.log --format linux-ssh --year 2026 --utc-offset +08:00 --success-after-fail
```

### ၂။ Ubuntu / Debian

```bash
sudo apt update
sudo apt install python3 unzip
unzip soc-log-analyzer.zip
cd soc-log-analyzer
python3 soc_analyzer.py --help
```

### ၃။ macOS

Mac မှာ Python မရှိသေးရင် [python.org](https://www.python.org/downloads/macos/) ကနေ ထည့်နိုင်ပါတယ်။ Homebrew ထည့်ထားပြီးသားဆိုရင် `brew install python` လည်း သုံးနိုင်ပါတယ်။

```bash
unzip soc-log-analyzer.zip
cd soc-log-analyzer
python3 --version
python3 soc_analyzer.py --help
```

Mac မှာ Linux SSH log နဲ့ Windows Security export ဖိုင်တွေကို စစ်လို့ရပါတယ်။ macOS ရဲ့ ကိုယ်ပိုင် unified authentication log ကို တိုက်ရိုက်ဖတ်တဲ့စနစ် မပါသေးပါဘူး။

### ၄။ Windows 10 / 11

[python.org](https://www.python.org/downloads/windows/) ကနေ Python ထည့်ပြီး PowerShell မှာ အောက်ပါ command တွေ သုံးပါ။

```powershell
Expand-Archive -LiteralPath .\soc-log-analyzer.zip -DestinationPath .
Set-Location .\soc-log-analyzer
py -3 --version
py -3 soc_analyzer.py --help
py -3 soc_analyzer.py examples/windows-sample.csv --format windows-csv --success-after-fail
```

`py -3` မရဘဲ `python` command ရရင် command တွေမှာ `py -3` နေရာကို `python` နဲ့ အစားထိုးပါ။

### ကိုယ်ပိုင် Linux SSH log စစ်နည်း

ကိုယ်ပိုင်စနစ် သို့မဟုတ် ခွင့်ပြုချက်ရှိတဲ့စနစ်မှာသာ အောက်ပါအတိုင်း ဖတ်ခွင့်ရထားတဲ့ log ကို သီးသန့် folder တစ်ခုထဲ ကူးယူပြီး စစ်ပါ။

```bash
umask 077
sudo cat /var/log/auth.log > auth-local.log
python3 soc_analyzer.py auth-local.log --format linux-ssh --year 2026 --utc-offset +08:00 --window 5 --threshold 5 --success-after-fail --json --output report.json
```

auth.log မရှိဘဲ systemd journal သုံးထားတဲ့ စနစ်မှာ SSH service နာမည်ကို အရင်စစ်ပြီး သင့်စနစ်နဲ့ ကိုက်ညီရင် ဒီလို export လုပ်ပါ။

```bash
umask 077
sudo journalctl -u ssh --since "24 hours ago" -o short-iso --no-pager > ssh-local.log
python3 soc_analyzer.py ssh-local.log --format linux-ssh --success-after-fail
```

ရက်စွဲမှာ နှစ်နဲ့ timezone မပါရင် log ဖိုင်ထဲက တကယ့်အချိန်နဲ့ကိုက်အောင် `--year` နဲ့ `--utc-offset` ကို ပြင်ပေးပါ။ နှစ်ကူးတဲ့ log၊ daylight-saving အချိန်ပြောင်းတဲ့ log တွေကို အပိုင်းခွဲစစ်ပါ။

### Windows Security log စစ်နည်း

အပေါ်က [English guide – Export your own Windows Security events](#export-your-own-windows-security-events) အပိုင်းမှာ PowerShell နဲ့ CSV/XML export လုပ်နည်း အပြည့်အစုံပြထားပါတယ်။ သင့် Security log ဖတ်ရှုခွင့်ရှိမှ အသုံးပြုပါ။ CSV export လုပ်ပြီးရင် ဒီ command နဲ့ စစ်နိုင်ပါတယ်။

```powershell
py -3 soc_analyzer.py security-local.csv --format windows-csv --window 5 --threshold 5 --success-after-fail --json --output report.json
```

XML ဖိုင် export လုပ်ထားရင်:

```powershell
py -3 soc_analyzer.py security-local.xml --format windows-xml --success-after-fail
```

Windows Event ID 4624 (login အောင်မြင်) နဲ့ 4625 (login မအောင်မြင်) ကိုသာ စစ်ပေးပါတယ်။ IP မပါတဲ့ event တွေကို အရေအတွက်ပြပေးပေမယ့် IP အခြေခံ သတိပေးချက်မှာ မထည့်ပါဘူး။ EVTX မူရင်း binary ဖိုင်ကို တိုက်ရိုက်ဖတ်လို့ မရသေးပါဘူး။

### Report ကို ဘယ်လိုဖတ်မလဲ

- `--window 5 --threshold 5` ဆိုတာ ၅ မိနစ်အတွင်း login မအောင်မြင်မှု ၅ ကြိမ်နဲ့အထက် ရှိတာကို သတိပေးဖို့ပါ။
- `--success-after-fail` က အရင်က အကြိမ်ကြိမ် မအောင်မြင်ခဲ့တဲ့ IP နဲ့ အကောင့်တူရာကို login အောင်မြင်သွားတာ ရှိမရှိ စစ်ပေးပါတယ်။
- `--json --output report.json` နဲ့ JSON report သိမ်းနိုင်ပါတယ်။ ရှိပြီးသားဖိုင်ကို ထပ်ရေးဖျက်မပစ်ပါဘူး။
- ပုံမှန် report မှာ IP နဲ့ အကောင့်အမည်ကို ဖုံးထားပေးပါတယ်။ တကယ်လိုအပ်မှ `--show-identifiers` သုံးပြီး သီးသန့်ထားပေးပါ။
- သတိပေးချက် မပေါ်တာဟာ လုံခြုံရေးပြဿနာ လုံးဝမရှိဘူးဆိုတဲ့ အာမခံချက် မဟုတ်ပါဘူး။ မဖတ်နိုင်တဲ့ event တွေရဲ့ အရေအတွက်ကိုလည်း ကြည့်ပေးပါ။
- Tool က ဖိုင်တွေကို ဖတ်ရုံပါ။ IP block လုပ်တာ၊ အကောင့်ပိတ်တာ၊ network scan လုပ်တာ မရှိပါဘူး။

**စမ်းသပ်မှု**

```bash
python3 -m unittest discover -s tests -v
```

Windows မှာ `py -3 -m unittest discover -s tests -v` သုံးပါ။ ဒီ release မှာ Linux ပေါ်က နမူနာဖိုင်တွေနဲ့ CLI စမ်းသပ်မှုတွေ အောင်ထားပါတယ်။ Windows/macOS စက်အစစ်နဲ့ စမ်းသပ်ထားတာတော့ မဟုတ်သေးပါဘူး။

ကိုယ်ပိုင် log ဖိုင်နဲ့ report ဖိုင်တွေကို GitHub public repository ထဲ မတင်ပါနဲ့။ မူရင်းအချက်အလက်ကို သီးသန့်သိမ်းပြီး လိုအပ်တဲ့သူနဲ့သာ မျှဝေပါ။

### References / ကိုးကားချက်များ

- [Microsoft: Event 4624 (successful logon)](https://learn.microsoft.com/windows/security/threat-protection/auditing/event-4624)
- [Microsoft: Event 4625 (failed logon)](https://learn.microsoft.com/windows/security/threat-protection/auditing/event-4625)
- [Python standard library](https://docs.python.org/3/library/)

### Quick help / အသုံးပြုနည်း

Run `python3 soc_analyzer.py help`, `python3 soc_analyzer.py -h`, or `python3 soc_analyzer.py --help` to see commands and practical examples. Windows users can replace `python3` with `py -3`.

အသုံးပြုနည်း ပြန်ကြည့်ချင်ရင် အပေါ်က help command သုံးမျိုးထဲက တစ်ခုကို ရိုက်လိုက်ပါ။ နမူနာ command တွေပါ ပေါ်လာပါမယ်။
