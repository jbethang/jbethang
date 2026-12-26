# Thakhin Keyboard Classic v1.0.1

<img src="../myanmar-keyboard/thakhin-logo.png" alt="Thakhin logo" width="100">

**[Direct Android APK download](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-v1.0.1.apk)** · [Source ZIP](downloads/thakhin-classic-source-v1.0.1.zip)

Separate Android keyboard app: `org.thakhin.keyboard.classic`. Android 8.0 or later.

1. Install the APK; keep the older keyboard installed if you wish.
2. Open Thakhin Classic → Enable Keyboard → enable Thakhin Classic in Android Settings.
3. Select Keyboard → Thakhin Classic; choose a text field in your messaging app.
4. Tap 🌐 to switch Myanmar/English. In Myanmar, type ေ then န for နေ; use ္ for Pali consonant stacking.
5. In English, type me and select မေတ္တာ or mean; ne suggests နေကောင်းလား and next. hi suggests hello. Offline shortcuts are local.
6. For voice, grant optional microphone permission and select a speech language. The offline preference requires a supported installed speech model; no API key is bundled.

Build, signature, embedded dictionary and stack encoding sample checks passed. Real-device validation of this Classic build is pending. Prior v5 emulator runner failed at SDK bootstrap before installation. Android voice depends on the phone's recognition service. Native iOS signing is not provided.

Myanmar3 layout: SIL Global MIT license; Noto Sans Myanmar font OFL. Both licenses included in source ZIP and APK.

APK SHA-256: `a6086aa1a16d06ae473a4dac5bee29175e2f96f0442e6664518a1602501d28bd`

Signing certificate SHA-256: `fa79cb15735f823b0a7c0503b276ab184c103959df21ff0e5b21176b31e5a425`.

## New in 1.0.1

- Long-press a Myanmar consonant after a base to stack it: တ then hold တ → တ္တ; မ then hold မ → မ္မ.
- For မေတ္တာ: ေ, မ, တ, hold တ, ာ. Or type `metta` in English and tap the suggestion (Space also expands it).
- 73 local aliases and prefix suggestions, including `me`, `ne`, `nkl`, `kzt`, `dhamma`, `buddha`, `sabba` and more. No API needed for suggestions. Physical-device validation of the new long-press behavior remains pending.
- [Previous Classic 1.0.0 APK](downloads/thakhin-classic-v1.0.0.apk)
