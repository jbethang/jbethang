# CH1N PHP Audit Shell

A professional, dependency-free, **read-only local CLI** for reviewing PHP security-related settings on systems you own or are authorized to administer.

**Developer:** CH1N CY63R

## Features
- Interactive command menu and non-interactive output.
- PHP runtime information and OpenSSL availability.
- Eight configuration checks, with OK / REVIEW / N/A labels and practical advice.
- No network requests, configuration edits, arbitrary OS commands or web-accessible shell.
- PHP CLI 8.x; no Composer packages required.

## Usage

Download [audit.php](audit.php), open your terminal in the download folder, then run:

```bash
php audit.php
```

Enter `audit` to review security settings, `info` for runtime details, or `exit` to close.

For a single audit without opening the interactive shell:

```bash
php audit.php --audit
```

## Myanmar guide / မြန်မာလို အသုံးပြုနည်း

ဒီ tool က ကိုယ်ပိုင် PHP environment ရဲ့ security setting တွေကို ဖတ်ပြီး စစ်ဆေးပေးတာပါ။ Server configuration ကို အလိုအလျောက် မပြောင်းပါဘူး။

1. MacBook Terminal မှာ `php --version` နဲ့ PHP ရှိမရှိ စစ်ပါ။
2. `audit.php` ဖိုင်ကို download လုပ်ပြီး ဖိုင်ရှိတဲ့ folder ထဲမှာ `php audit.php` ကို run ပါ။
3. `audit` ရိုက်ရင် setting တစ်ခုချင်းစီကို OK / REVIEW / N/A နဲ့ ပြပေးပါမယ်။
4. `REVIEW` ဆိုတာ ပြန်စစ်ဖို့ အကြံပြုချက်ပါ။ Vulnerability အတည်ပြုချက် မဟုတ်ပါဘူး။
5. `exit` ရိုက်ပြီး ပိတ်နိုင်ပါတယ်။

CLI configuration နဲ့ web server (PHP-FPM/Apache) configuration မတူနိုင်ပါတယ်။ Production ပြင်ဆင်မှု မလုပ်ခင် သက်ဆိုင်ရာ web runtime ရဲ့ settings ကို သီးခြားစစ်ဆေးပါ။ HTTPS application တွေအတွက် cookie security ကို သက်ဆိုင်ရာ deployment နဲ့အညီ စိစစ်ပါ။

## Verification

Run the local smoke tests from this directory:

```bash
bash test.sh
```

The tests lint the PHP code, exercise interactive and non-interactive modes, and confirm unrecognized input is rejected. No external targets are contacted.
