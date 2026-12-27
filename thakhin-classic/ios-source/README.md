# Thakhin Keyboard Classic — iOS v1.2.9

Native iPhone/iPad custom keyboard extension. iOS v1.2.7 calibrated iPad Myanmar and English sizes separately and removes the phone-only landscape height cap on iPad. Target: iOS/iPadOS 16+. The system keyboard uses the local Myanmar/English layouts, dictionaries and UI rather than a web page. The containing app includes setup, a typing test field and the palette gallery.

**Status:** Swift tests, simulator and unsigned iOS/iPadOS device builds passed in [GitHub Actions](https://github.com/jbethang/jbethang/actions/runs/52121892325). Apple signing and physical iOS testing are still required. It is not an installable IPA or an App Store/TestFlight release.

## What is new in v1.2.9

- Logo-inspired deep indigo, blue-white settings panels and icons; Burmese-first controls with helpful English labels. The ordinary typing layout, font sizes, selectable theme palettes and spelling/typing behavior from v1.2.8 are preserved.
- Translate in the companion app now has Camera and Photos using local Apple Vision OCR for available scripts/languages. Voice uses Apple Speech with explicit microphone/speech permission, a transcript preview and a stop control; supported locales vary by device and may require internet. Unsupported languages are not silently fabricated. No photo/audio files are saved by Thakhin. Users review recognized text and choose to use it in the editable Translate field.
- Full-sentence translation uses the existing explicit Google Translate handoff; offline keyboard translation supports 40 phrase pairs. iOS keyboard extensions cannot access the microphone. The new media and settings UI compiled successfully; physical camera, speech, OCR and sizing tests remain to be done.

## What was added in v1.2.8

- The containing Thakhin app now has a Translate tab for user-entered or pasted text, with Myanmar, English, Malay, Chinese, Thai, Arabic, Japanese, Hindi, Indonesian and other target choices. Tap Copy text & open Google Translate, then paste on the opened Google Translate page and copy the result back. Internet is required; the keyboard does not transmit text, and the browser URL never contains source text. No embedded API key or purchase.
- The keyboard Translate menu retains its limited 40 offline phrase pairs, and gives directions for full sentences. The Apple Dictation handoff remains; the keyboard itself cannot use the microphone.

## What changed in v1.2.7

- Balanced iPad default: 56 pt row height, 34 pt Myanmar glyph font, 26 pt English font. Both languages use the same row height; actual glyph appearance depends on the iOS font. Independently adjustable sizes, and reset to balanced settings.
- Apple Dictation handoff: Voice → choose an Apple keyboard using the globe button, then its microphone. Thakhin itself cannot access the microphone. No Full Access, secrets, or background capture.
- v1.2.6 was installed and Myanmar typing/suggestions worked in Messenger on a real iPad. v1.2.9 compiled and passed core checks; new media, settings and translation handoff still need real-device confirmation.

## Features

- Classic four-row Myanmar Unicode layout, English QWERTY, Shift, rare Myanmar/Paḷi characters, stacked consonants, numbers/symbols, system globe and separate MY/EN switch.
- Original Android local 76k+ English and 44k+ Myanmar lexicon assets, common typo suggestions, conservative Space correction, immediate Backspace undo, and Roman shortcuts. K → Keyboard/Kill; မေ → မေတ္တာ; နေ → နေကောင်းလား. No personalized learning or typed-text storage.
- Context and emoji suggestions, over 3,900 bundled Unicode emoji records (glyph availability depends on iOS), and 22 original color palettes.
- Large toolbar arrow, Shift/Delete/Return controls; long-press stacked Myanmar consonants and delete; experimental local swipe matcher using the curated common words. Tap › then the grid for the menu.
- Quick phrases, 40-pair offline Myanmar/English phrase translation, Zawgyi/Unicode conversion previews (Rabbit-Java rules, MIT), bounded calculator, left/right one-handed width, key and Myanmar glyph size, haptic and spelling controls.
- Full Access is **not requested**. The native extension stores appearance preferences locally. Android-style voice recognition, floating input window, clipboard history and per-theme imported photos are not provided on iOS; use system dictation/paste and system-supported features where appropriate. The companion app previews themes; change the active palette inside the keyboard's menu. Swipe matching and host-app text editing behavior must be tested on actual iPhones/iPads.

## Direct download

[Download complete iOS source ZIP](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-xcode-v1.2.9.zip) · [Burmese / English download and install guide](DOWNLOAD-GUIDE.md) · [SHA-256](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-xcode-v1.2.9.zip.sha256). This is development source, not a signed IPA.

## Build and install the native development app

On a Mac, install Xcode 16+. Unzip this Xcode-ready package and open `ThakhinKeyboard.xcodeproj` directly. The project, shared scheme and generated icon are included; no Homebrew or XcodeGen is needed. Sign in with your Apple Account in Xcode → Settings → Accounts. You may use a free Personal Team for local personal-device testing. Public distribution requires appropriate Apple membership and signing.

Select the **Thakhin** scheme. Run in an iPhone/iPad simulator for testing. For real device deployment, select an Apple development team in both **Thakhin** and **ThakhinExtension**, using team-registered unique bundle IDs as needed. Xcode signs and embeds the extension when building the containing app.

1. Install/run the signed containing app.
2. Settings → General → Keyboard → Keyboards → Add New Keyboard → Thakhin Keyboard.
3. Switch via the system globe.
4. Test in Notes or another app that permits third-party keyboards.

The extension cannot enable itself; iOS substitutes the system keyboard in secure or restricted fields. Distribution to the public requires Apple signing and an appropriate TestFlight/App Store distribution and review flow. The Android APK is not an iOS installer.

## Test and privacy

The same original public Android language assets are bundled without changes. Licenses for the SCOWL English lexicon, myWord, Unicode Emoji, Myanmar3, and Rabbit-Java are in Resources. Theme, typo, context, and conversion tables were derived from the existing project. No network code, microphone entitlement, clipboard collection, Full Access or keystroke logs.

```bash
swiftc Keyboard/Core.swift Tests/main.swift -o /tmp/thakhin-ios-core
/tmp/thakhin-ios-core Resources
```

GitHub Actions [iOS unsigned build](https://github.com/jbethang/jbethang/actions/workflows/thakhin-ios.yml) runs the core checks and compiles simulator/device targets. Developer artifacts are not signed iPhone installers. Physical tests are still required for both languages, host editor replacement and undo, selection safety, gesture typing, secure fields, larger layout, emoji/Paḷi rendering and keyboard switching.

Apple documentation: https://developer.apple.com/documentation/uikit/creating-a-custom-keyboard and https://developer.apple.com/documentation/uikit/configuring-open-access-for-a-custom-keyboard.

### Source maintenance
Myanmar key-row parsing uses Unicode scalars, keeping vowel marks and the Paḷi virama independent. Core tests explicitly validate each key; the Swift tests and native Xcode build passed on a GitHub-hosted macOS runner. Signed public installation still requires Apple provisioning.
