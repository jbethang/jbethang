# Thakhin Keyboard Classic v1.0.2

<img src="../myanmar-keyboard/thakhin-logo.png" alt="Thakhin logo" width="100">

**[Direct Android APK download](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-v1.0.2.apk)** · [Complete source ZIP](downloads/thakhin-classic-source-v1.0.2.zip) · [Browse updated source](source/)

Android 8+ · Separate app package `org.thakhin.keyboard.classic`. Existing Classic installations can update in place.

## Updated in 1.0.2

- Larger everyday key size: 50 dp key rows, larger 22 sp letter labels, 44 dp suggestions; companion keys now 52 px.
- 104 offline aliases and prefix suggestions, shared between the native keyboard and companion typing editor. `me` shows မေတ္တာ, mean and နေကောင်းလား. `ne` → နေကောင်းလား; `metta` → မေတ္တာ; `cetana` / `setana` → စေတနာ.
- Myanmar/Pali typing: type ေ first before a consonant. Long-press a consonant after a base to add its subscript, or after a vowel mark to insert a doubled stack.
- To type မေတ္တာ: ေ, မ, တ, hold တ, ာ. To type စေတနာ: ေ, စ, တ, န, ာ.
- Voice typing: tapping the mic again requests completion instead of cancelling; stale recognition callbacks are ignored, and Android speech errors are explained. Voice recognition still needs a compatible speech provider, language model and microphone permission. Offline mode depends on the installed language model.

## Install & use

Install APK → open Thakhin Keyboard Classic → Enable Keyboard → turn it on in Android Settings → Select Keyboard → select Classic. Tap 🌐 for Myanmar/English. Allow microphone only when you want voice typing.

## Verification

12 JavaScript typing-core assertions passed, including Myanmar/Pali sequences and offline suggestions. Native APK compiled and its embedded dictionary, voice listener and stacking handlers were inspected; signature and public download verified. A browser UI test could not run because the browser binary was unavailable; real Android microphone and long-press behavior still need on-device testing.

Source ZIP contains the full apktool project, fonts, licenses, assets and test file; source/ contains the updated human-readable modules. Myanmar3 SIL Global MIT license and Noto Sans Myanmar OFL included in APK and archive. No API key bundled.

APK SHA-256: `51e88f68be613ebd7abe5b4af66cc0ced380b73f59ad9ee1ccd7a7eb52eeadf0`

Signing certificate SHA-256: `fa79cb15735f823b0a7c0503b276ab184c103959df21ff0e5b21176b31e5a425`

Previous releases: [1.0.1 APK](downloads/thakhin-classic-v1.0.1.apk) · [1.0.0 APK](downloads/thakhin-classic-v1.0.0.apk).
