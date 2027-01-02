# CH1N PHP Audit Shell

**Developer:** CH1N CY63R

Local, read-only PHP security configuration audit tool for Kali Linux, Windows, macOS and Ubuntu. Requires PHP CLI 8.x; no Composer dependencies.

## မင်္ဂလာပါဗျာ 👋

PHP နဲ့ website တစ်ခု တည်ဆောက်တဲ့အခါ code မှန်နေရုံနဲ့ မပြီးသေးဘူးနော်။ PHP ရဲ့ security setting တွေကိုလည်း ပြန်စစ်ဖို့ လိုပါတယ်။ အဲဒါကို Terminal တစ်ခုတည်းကနေ လွယ်လွယ်ကူကူ စစ်နိုင်အောင် ဒီ tool လေးကို စီစဉ်ထားပါတယ်။

ဒီ shell ကို run ပြီး `audit` လို့ ရိုက်လိုက်ရင် PHP security setting ရှစ်ခုကို ဖတ်ပြီး အဆင်ပြေမပြေ ပြပေးပါမယ်။ `info` ရိုက်ရင် PHP version၊ OS နဲ့ OpenSSL ရှိမရှိ သိနိုင်ပါတယ်။ ဘာ setting မှ အလိုအလျောက် မပြောင်းဘူး၊ network ကိုလည်း မချိတ်ပါဘူး။ ကိုယ်ပိုင်စက်နဲ့ ခွင့်ပြုထားတဲ့ lab မှာ လေ့လာစစ်ဆေးဖို့ ရည်ရွယ်ပါတယ်။

## Download

**[audit.php — Download source](https://raw.githubusercontent.com/jbethang/jbethang/main/security-tools/php-audit-shell/audit.php)**

Link ကိုဖွင့်ပြီး `audit.php` နာမည်နဲ့ သိမ်းထားပါ။ ပြီးရင် ကိုယ်သုံးနေတဲ့ OS အလိုက် အောက်ကနည်းကို လိုက်လုပ်ရုံပါပဲ။

## 1. Kali Linux / Ubuntu

အရင်ဆုံး Terminal ဖွင့်ပြီး PHP ရှိမရှိ စစ်ကြည့်ပါ။
```bash
php --version
```
PHP မရှိသေးဘူးဆိုရင် အောက်က command နှစ်ကြောင်းကို တစ်ကြောင်းချင်း run ပါ။
```bash
sudo apt update
sudo apt install php-cli
```
Download သိမ်းထားတဲ့ folder ထဲသွားပြီး shell ကို ဖွင့်ကြည့်လိုက်ပါ။ ဥပမာ Downloads ထဲသိမ်းထားရင်:
```bash
cd ~/Downloads
php audit.php
```
[Kali PHP package documentation](https://www.kali.org/tools/php-defaults/)

## 2. Windows (PowerShell)

Windows မှာလည်း WSL လိုတာ မဟုတ်ပါဘူး။ PHP CLI တင်ထားရင် PowerShell ကနေ တိုက်ရိုက် run လို့ရပါတယ်။

1. [Official PHP for Windows](https://windows.php.net/download/) မှ PHP 8.x ZIP ကို ကိုယ့်စက်နဲ့ ကိုက်ညီတဲ့ build ရွေးပြီး download လုပ်ပါ။ ZIP ကို ဥပမာ `C:\PHP` ထဲ ဖြည်ပါ။ Visual C++ runtime လိုအပ်ရင် [PHP installation guide](https://www.php.net/manual/en/install.windows.manual.php) အတိုင်း တင်ပါ။
2. `C:\PHP` ကို ကိုယ့် User PATH ထဲ ထပ်ထည့်ပါ။ မူရင်း PATH ကို မဖျက်ပါနဲ့။ PowerShell အသစ်ဖွင့်ပြီး စစ်ပါ။
```powershell
php --version
```
3. Downloads ထဲမှာ ဖိုင်ရှိတယ်ဆိုရင်:
```powershell
cd "$HOME\Downloads"
php .\audit.php
```
PATH မသတ်မှတ်ရသေးရင် `& 'C:\PHP\php.exe' .\audit.php` လို့ run လို့လည်း ရပါတယ်။

## 3. macOS / MacBook (Apple Silicon or Intel)

Terminal မှာ `php --version` ကို အရင်ရိုက်ကြည့်ပါ။ PHP မရှိမှ Homebrew နဲ့ တင်ပါ။
```bash
brew install php
```
Homebrew ရှိပြီး `brew` မတွေ့ရင် Apple Silicon စက်မှာ `eval "$(/opt/homebrew/bin/brew shellenv)"` နဲ့ လက်ရှိ Terminal ရဲ့ PATH ကို ပြင်နိုင်ပါတယ်။
```bash
cd ~/Downloads
php audit.php
```
[Homebrew PHP formula](https://formulae.brew.sh/formula/php)

## Shell ထဲမှာ ဘာရိုက်ရမလဲ?

| Command | ဘာလုပ်ပေးလဲ |
|---|---|
| `info` | PHP version၊ OS၊ OpenSSL ပြပေးမယ် |
| `audit` | PHP configuration ရှစ်ခုကို စစ်ပေးမယ် |
| `help` | ရိုက်လို့ရတဲ့ command တွေ ပြန်ပြမယ် |
| `exit` | Shell ပိတ်မယ် |

Shell ကို မဖွင့်ဘဲ တစ်ခါတည်း စစ်ချင်ရင် OS အားလုံးမှာ:
```bash
php audit.php --audit
```

## Terminal screenshots / အလုပ်လုပ်ပုံ

ဒါက အလှပြဖို့ ရေးထားတဲ့ နမူနာရလဒ် မဟုတ်ပါဘူး။ GitHub Actions မှာ တကယ် run ထားတဲ့ terminal output ကို ပုံအဖြစ် ပြန်ဖော်ပြထားတာပါ။ 

### Kali Linux (official Kali rolling container)

![Actual Kali Linux terminal output](screenshots/kali-terminal.svg)

### Windows (GitHub-hosted Windows runner)

![Actual Windows terminal output](screenshots/windows-terminal.svg)

### macOS (GitHub-hosted runner)

![Actual macOS terminal output](screenshots/macos-terminal.svg)

[နောက်ဆုံး CI run](https://github.com/jbethang/jbethang/actions/runs/53290297609) မှာ Kali Linux (official container)၊ Windows၊ Ubuntu နဲ့ macOS အားလုံး PASS ဖြစ်ပါတယ်။ ပုံတွေက ကိုယ်ပိုင်စက်ရဲ့ security report မဟုတ်ဘဲ CI test environment မှာ run ခဲ့တဲ့ ရလဒ်တွေပါ။

## ရလဒ်ကို ဘယ်လိုနားလည်ရမလဲ?

- **OK** — tool ရဲ့ အကြံပြု setting နဲ့ ကိုက်ညီတယ်။
- **REVIEW** — setting ကို ထပ်စစ်ဖို့ လိုတယ်။ တကယ့် vulnerability လို့ အတည်မပြုသေးဘူး။
- **N/A** — လက်ရှိ PHP runtime မှာ setting မရှိဘူး။

ဥပမာ `display_errors` က On ဖြစ်နေရင် production မှာ error အသေးစိတ်ကို အများမြင်မနေအောင် ပြန်စစ်သင့်ပါတယ်။ `session.cookie_secure` ကတော့ HTTPS သုံးတဲ့ application နှင့် သက်ဆိုင်ပါတယ်။ CLI မှာ တွေ့တဲ့ setting က Apache/PHP-FPM မှာ သုံးနေတဲ့ setting နဲ့ ကွာနိုင်တာကြောင့် production configuration မပြင်ခင် web runtime ကို သီးသန့် အတည်ပြုပါ။

## Verification / စမ်းသပ်မှု

ဒီ tool က arbitrary OS command တွေကို run မလုပ်ပါဘူး။ သတ်မှတ်ထားတဲ့ read-only commands တွေပဲ အသုံးပြုနိုင်ပြီး web server ကနေ ခေါ်ရင် HTTP 403 နဲ့ ပိတ်ထားပါတယ်။

Test script ကို Git Bash (Windows) သို့မဟုတ် Linux/macOS Terminal မှာ ဖိုင်တွေရှိတဲ့ folder ကနေ run ပါ:
```bash
bash test.sh
```
PHP syntax၊ menu၊ audit mode နဲ့ မသိတဲ့ command တွေကို ပယ်ချတာ စစ်ပေးပါတယ်။ [GitHub Actions results](https://github.com/jbethang/jbethang/actions/workflows/php-audit-shell.yml)

