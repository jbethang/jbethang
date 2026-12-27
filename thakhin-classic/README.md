# Thakhin Keyboard Classic v1.1.0

<img src="../myanmar-keyboard/thakhin-logo.png" alt="Thakhin Keyboard logo" width="100">

**[⬇ Direct Android APK Download](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-v1.1.0.apk)** · [Complete source ZIP](downloads/thakhin-classic-source-v1.1.0.zip) · [Native Java source](native-source/)

Android 8+ (API 26), application ID `org.thakhin.keyboard.classic`. Update over Classic 1.0.x using the same release signature.

### Native rewrite

- Native Java system keyboard and setup screen. APK reduced from 386,384 bytes to 172,893 bytes. Redundant Android WebView editor, experimental glide, translation, handwriting and unsupported AI integration removed from this package.

- Myanmar / English / Pali, numbers, symbols, emoji, theme picker, long-press delete, optional voice and Cyber Matrix ticker.

- Local composing state displays predictions as you type, without needing a separate screen. 104 offline aliases. me → မေတ္တာ / mean / နေကောင်းလား; metta → မေတ္တာ; cetana → စေတနာ; ne → နေကောင်းလား.

- Front vowel: ေ then န → နေ. Pali: တ then hold တ → တ္တ; ေ, မ, တ, hold တ, ာ → မေတ္တာ.

- No direct Internet permission or bundled API key. Android speech provider may need Internet or installed language support when the mic is explicitly used. Voice and local Roman suggestions are disabled in password fields.

### Installation

Install APK → open Thakhin Keyboard Classic → Enable Keyboard → select Thakhin Keyboard Classic → Select Keyboard. Tap 🌐 to change Myanmar / English. Allow microphone only if you want voice typing.

### Verification

Native Java and DEX build passed; 21 typing-engine and 18 RomanInput state assertions passed. Package, input-method service, certificate and 104 bundled aliases verified. No physical Android or microphone integration test available yet.

APK SHA-256: `8819b4166589facfaf5b6e65bc5453455c86a4800f7fce3291d659cee6ba017d`

Signing certificate SHA-256: `fa79cb15735f823b0a7c0503b276ab184c103959df21ff0e5b21176b31e5a425`

Original Myanmar3 MIT and Noto font OFL licenses are in the APK and native source. Private signing keys are not included.

Previous release: [v1.0.2 APK](downloads/thakhin-classic-v1.0.2.apk) · [Legacy web typing editor](https://jbethang.github.io/jbethang/myanmar-keyboard/) · [Previous smali source](source/). The v1.1.0 Android keyboard is separate from the older web editor; iOS native installation is not provided.
