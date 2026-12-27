# Thakhin Keyboard Classic v1.2.2

<img src="../myanmar-keyboard/thakhin-logo.png" alt="Thakhin logo" width="100">

**[⬇ Direct Android APK](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-v1.2.2.apk)** · [Complete source ZIP](downloads/thakhin-classic-source-v1.2.2.zip) · [Native Java source](native-source/) · [Contribution guide](native-source/CONTRIBUTING.md) · [Theme gallery](https://jbethang.github.io/jbethang/thakhin-classic/#themes)

Android 8+; same package and signing certificate as Classic v1.1.0. Update in place.

### Updates

- New Home and Settings layout with grouped controls, larger adjustable Myanmar glyphs (20–30 sp, default 26) and compact keyboard rows.
- 3,972 Unicode emoji sequences/components, grouped into 10 offline categories; availability depends on Android font. English swipe typing uses local word matching with candidates. Real device gesture tests are pending.
- Set your own per-theme spacebar image through the Android image picker. The image stays on your device and is never uploaded or included in public source.

- Native Home / Themes / Settings with 22 free offline themes and preview cards. Everyday, Heritage, Cosmos, Sport and Cozy palettes. Original patterns; no copied premium artwork or team logos.

- Compact waveform voice key; one globe for Myanmar/English; 123 opens Myanmar digits first in Myanmar mode, with symbols accessible in the numeric panel. Spacebar is plain except for five original unofficial football fan badges: Arsenal, Manchester United, Manchester City, Liverpool and Chelsea. Old ticker and status branding removed.

- Adjustable English key height 48–64 dp, default 56; Myanmar six-row layout now fits within the English four-row height; optional haptic/sound. Myanmar stacked consonants and Pali rare letters directly available. `က → ဏ → ္ → ဍ → ာ = ကဏ္ဍာ`. `ခ → န → ္ → ဓ → ာ = ခန္ဓာ`.

- 108 offline word aliases including me, ne, metta, cetana, kanda and kandha. Voice recognition uses the previously working Android speech path; actual offline speech depends on the phone's language model.

### Install

Download APK → open Thakhin → Enable Keyboard → Select Keyboard. All themes are bundled; no Internet permission, account, paid theme or API key required for keyboard typing.

### Verification

Emoji catalog/page integrity, English glide matching and font bounds tests passed. Real device UI, microphone, gesture and image picker tests still pending.

25 typing-engine assertions and 18 RomanInput assertions passed, plus 22 palette/key size/contrast checks. Native Java and DEX compiled; input method, certificate and direct APK verified. New design's physical Android UI and microphone integration remain untested.

APK SHA-256: `1218f2744d41cab65a9bf894c0dbaae8731c6fbdca45f240b01c9806acb59b58`

Signing certificate SHA-256: `fa79cb15735f823b0a7c0503b276ab184c103959df21ff0e5b21176b31e5a425`

### Contribute

Public source and test files are in [native-source](native-source/). Read [CONTRIBUTING.md](native-source/CONTRIBUTING.md) before opening a pull request. Myanmar3 MIT and Noto OFL license files remain included; no signing credentials published.

[Previous v1.2.1 APK](downloads/thakhin-classic-v1.2.1.apk) · [Previous v1.2.0 APK](downloads/thakhin-classic-v1.2.0.apk) · [Previous v1.1.0 APK](downloads/thakhin-classic-v1.1.0.apk) · [Legacy web keyboard](https://jbethang.github.io/jbethang/myanmar-keyboard/)
