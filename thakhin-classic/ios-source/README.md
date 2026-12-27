# Thakhin Keyboard Classic — iOS v1.2.6

Native iPhone/iPad custom keyboard extension port of the current Android Classic source. Target: iOS/iPadOS 16+. The system keyboard uses the local Myanmar/English layouts, dictionaries and UI rather than a web page. The containing app includes setup, a typing test field and the palette gallery.

**Status:** native source; unsigned, and physical iOS testing is required. It is not an installable IPA or an App Store/TestFlight release.

## Features

- Classic four-row Myanmar Unicode layout, English QWERTY, Shift, rare Myanmar/Paḷi characters, stacked consonants, numbers/symbols, system globe and separate MY/EN switch.
- Original Android local 76k+ English and 44k+ Myanmar lexicon assets, common typo suggestions, conservative Space correction, immediate Backspace undo, and Roman shortcuts. K → Keyboard/Kill; မေ → မေတ္တာ; နေ → နေကောင်းလား. No personalized learning or typed-text storage.
- Context and emoji suggestions, over 3,900 bundled Unicode emoji records (glyph availability depends on iOS), and 22 original color palettes.
- Large toolbar arrow, Shift/Delete/Return controls; long-press stacked Myanmar consonants and delete; experimental local swipe matcher using the curated common words. Tap › then the grid for the menu.
- Quick phrases, 40-pair offline Myanmar/English phrase translation, Zawgyi/Unicode conversion previews (Rabbit-Java rules, MIT), bounded calculator, left/right one-handed width, key and Myanmar glyph size, haptic and spelling controls.
- Full Access is **not requested**. The native extension stores appearance preferences locally. Android-style voice recognition, floating input window, clipboard history and per-theme imported photos are not provided on iOS; use system dictation/paste and system-supported features where appropriate. The companion app previews themes; change the active palette inside the keyboard's menu. Swipe matching and host-app text editing behavior must be tested on actual iPhones/iPads.

## Direct download

[Download complete iOS source ZIP](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-source-v1.2.6.zip) · [Burmese / English download and install guide](DOWNLOAD-GUIDE.md) · [SHA-256](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-source-v1.2.6.zip.sha256). This is development source, not a signed IPA.

## Build and install the native development app

On a Mac, install Xcode 16+ and [XcodeGen](https://github.com/yonaskolb/XcodeGen). Download and unzip the package first; in Terminal, enter the extracted Thakhin-Keyboard-iOS-v1.2.6 folder (or the repository’s thakhin-classic/ios-source directory):

```bash
brew install xcodegen
bash prepare.sh
open ThakhinKeyboard.xcodeproj
```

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
Myanmar key-row parsing uses Unicode scalars, keeping vowel marks and the Paḷi virama independent. Core tests explicitly validate each key; the native Xcode build is being rechecked on a GitHub-hosted macOS runner. Signed public installation still requires Apple provisioning.
