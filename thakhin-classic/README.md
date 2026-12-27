# Thakhin Keyboard Classic v1.3.3 (Android)

<img src="../myanmar-keyboard/thakhin-logo.png" alt="Thakhin logo" width="100">

**[⬇ Direct Android APK](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-v1.3.3.apk)** · [Complete source ZIP](downloads/thakhin-classic-source-v1.3.3.zip) · [Native Java source](native-source/) · [Contribution guide](native-source/CONTRIBUTING.md) · [Theme gallery](https://jbethang.github.io/jbethang/thakhin-classic/#themes)

**[⬇ Mac/Xcode-ready iOS ZIP v1.2.9](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-xcode-v1.2.9.zip)** · [iOS download & install guide (မြန်မာ / English)](ios-source/DOWNLOAD-GUIDE.md) · [iOS web guide](https://jbethang.github.io/jbethang/thakhin-classic/ios-download.html) · [iOS ZIP SHA-256](downloads/thakhin-classic-ios-xcode-v1.2.9.zip.sha256) · [Native iOS source](ios-source/README.md) · [iOS CI](https://github.com/jbethang/jbethang/actions/workflows/thakhin-ios.yml)

The iOS ZIP includes the generated Xcode project. Core tests, simulator and unsigned device compilation passed. v1.2.6 was installed and used on a physical iPad; v1.2.9 Burmese-first settings and companion camera/photo OCR/voice input still require device testing. It is **not a signed IPA** or public TestFlight/App Store release.

Android 8+; same package and signing certificate as Classic v1.1.0. Update in place.

### Updates

- Android v1.3.3: Two-line theme question, display label ဗမာ (Burma), built-in ethnic flag spacebar logos 20% smaller, and Manchester United uses the same local playful unlock. Other themes and standard emoji remain available.
- Android v1.3.2: Fix ethnic theme chooser with two large custom buttons and no explanatory text.
- Android v1.3.1: Eight ethnic flag themes (30 total); original flag artwork centered on each theme's spacebar. Emoji > အလံ inserts standard colored emoji and the Burmese name as plain text in external apps, not true Unicode ethnic flag emoji. Local single-character custom glyphs remain in the Thakhin companion typing test. The eight new themes use an optional local playful prompt; any user can select the unlock answer or retry; no actual identity verification or payment. Flag photo/sticker sharing removed; Translate camera/photo remains unchanged.
- Android v1.2.9: Companion Home Translate card with editable source, target language selector, free offline exact phrases and explicit Google Translate/text handoff. Voice uses the installed Android speech service, supplies editable transcription and stops when the app leaves the foreground.
- Camera uses a URI-granted temporary capture; Photos uses Android's system photo/document picker without general gallery or camera permissions. Review the chosen image, then explicitly open it with a compatible OCR/translation app (Google Translate or chooser), or launch Google Translate/Lens camera separately. Thakhin does not contain a native OCR engine and does not automatically upload pictures. Chosen external apps may use internet. Camera and OCR-app behavior need handset testing.
- Burmese-first settings, grouped control cards and toolbar tool-menu panels use original Thakhin blue/navy/indigo branding. Existing v1.2.8 typing layouts, active theme and live translation behavior are preserved.

- Android v1.2.8 Live Translate: type a separate Myanmar/English source, choose a target from 24 native-name/English language options, preview and tap ✓ to insert or × to discard. No automatic host edits or message sending. Free offline exact phrase tables include 40 Myanmar/English pairs, 18 phrases in 11 additional languages and nine phrases in 11 more. Arbitrary text is not translated offline; explicitly open the typed source in Google Translate or another compatible translation app.
- Optional Google Cloud Translation Basic v2 works only after your own API key and separate consent per session; it may incur fees and needs billing setup. The key is kept in memory only, no source or result history is saved, and the only direct network destination is translation.googleapis.com. Debounced/capped requests, stale-result checks and private-field restrictions are included. No key is needed for keyboard typing or offline exact phrase mode. Live Cloud/device behavior remains untested.

- Android v1.2.7: Tap the waveform, speak, and see a live preview whenever the installed speech provider emits partial results. Its final result is inserted automatically when it detects the speech has ended; no second tap required. Private fields and changes of editor cancel voice safely. Providers can omit partial results or lack Burmese speech models.
- Translation: exact 40 Myanmar/English offline phrase pairs retained. Explicitly select or copy text and tap Google Translate or choose another compatible app; other apps may require internet. The result can be copied back into the editor. No background network requests or new permissions.

- Myanmar autocomplete with 44,534 local entries, longest matching suffix, frequent words, and contextual phrases. Examples: မေ → မေတ္တာ, စေ → စေတနာ, နေ → နေကောင်းလား. The lexicon is derived from the [MIT-licensed myWord dictionary](https://github.com/ye-kyaw-thu/myWord), with original Thakhin phrases. No corpus sentences included.
- Common Myanmar misspellings suggested; a conservative set of whole trailing runs auto-corrects on Space. Contextual emoji and separate Myanmar spelling/emoji toggles. Immediate Backspace can undo automatic correction. Larger prediction vocabulary is separate from the existing Myanmar swipe matcher.

- English offline spelling and prefix suggestions with 76,312 local entries (SCOWL/Hunspell vocabulary plus curated rankings and common typos). K → Keyboard, Kill; hel → hello and greeting emoji. Common spelling errors corrected on Space; immediate Backspace undoes a replacement. Known words and existing user-defined Myanmar/Pali shortcuts are preserved. Separate autocorrect and emoji suggestion switches in Settings.
- Contextual next-word suggestions and larger toolbar/Shift/Enter/Delete arrow glyphs. English waveform mic in suggestion strip, prior 12 tools retained.

- 12-tool native menu with emoji, voice, clipboard, quick phrases, calculator, Zawgyi/Unicode conversion, one-handed controls, translation, themes, floating keyboard, height and settings. Open with › → grid.
- Manual private clipboard saving and removal; no background clipboard collection. Quick phrases can be saved from selected/copied text. Calculator supports Myanmar/English digits. Rabbit-Java encoding conversion is offline (MIT). Translation is limited to 40 offline common phrase pairs; other text can be opened in an installed compatible text-processing/translation app. As of v1.2.8 Internet permission enables optional, off-by-default Google Cloud translation only.
- Floating and one-handed layout, adjustable keyboard height. Device validation is pending for the tool UI, floating window, clipboard, voice, and actual swipe gestures.

- Myanmar four-row keyboard, Shift and rare-character panel, single suggestion/tool strip. On-device Myanmar and English swipe typing with gesture trace, 354 local Burmese words and contextual completions. Real-device gesture validation pending.

- New Home and Settings layout with grouped controls, larger adjustable Myanmar glyphs (20–30 sp, default 26) and compact keyboard rows.
- 3,972 Unicode emoji sequences/components, grouped into 10 offline categories; availability depends on Android font. English swipe typing uses local word matching with candidates. Real device gesture tests are pending.
- Set your own per-theme spacebar image through the Android image picker. The image stays on your device and is never uploaded or included in public source.

- Native Home / Themes / Settings with 22 free offline themes and preview cards. Everyday, Heritage, Cosmos, Sport and Cozy palettes. Original patterns; no copied premium artwork or team logos.

- Compact waveform voice key; one globe for Myanmar/English; 123 opens Myanmar digits first in Myanmar mode, with symbols accessible in the numeric panel. Spacebar is plain except for five original unofficial football fan badges: Arsenal, Manchester United, Manchester City, Liverpool and Chelsea. Old ticker and status branding removed.

- Adjustable English key height 48–64 dp, default 56; Myanmar four-row layout; optional haptic/sound. Myanmar stacked consonants and Pali rare letters directly available. `က → ဏ → ္ → ဍ → ာ = ကဏ္ဍာ`. `ခ → န → ္ → ဓ → ာ = ခန္ဓာ`.

- 108 offline word aliases including me, ne, metta, cetana, kanda and kandha. Voice recognition uses the previously working Android speech path; actual offline speech depends on the phone's language model.

### Install

Download APK → open Thakhin → Enable Keyboard → Select Keyboard. All themes are bundled; no internet, account, paid theme or API key required for keyboard typing and exact offline phrase translation.

### Verification

24 new Myanmar spelling tests, 25 English spelling tests and 19 keyboard tool tests passed. All eleven Java test suites passed, including 23 camera-cache path/expiry, 166 live-translation and 14 dictation-session assertions. Real handset interaction is not yet verified.

Emoji catalog/page integrity, English glide matching and font bounds tests passed. Real device UI, microphone, gesture and image picker tests still pending.

25 typing-engine assertions and 18 RomanInput assertions passed, plus 30 palette/key size/contrast checks. Native Java and DEX compiled; input method, certificate and direct APK verified. New design's physical Android UI and microphone integration remain untested.

APK SHA-256: `a12ec5e7d7d7433e992b747cb1bcf051786e0211c73a06411221cb6b54ded03f`

Signing certificate SHA-256: `fa79cb15735f823b0a7c0503b276ab184c103959df21ff0e5b21176b31e5a425`

### Contribute

Public source and test files are in [native-source](native-source/). Read [CONTRIBUTING.md](native-source/CONTRIBUTING.md) before opening a pull request. Myanmar3 MIT and Noto OFL license files remain included; no signing credentials published.

[Previous v1.3.2 APK](downloads/thakhin-classic-v1.3.2.apk) · [Previous v1.3.1 APK](downloads/thakhin-classic-v1.3.1.apk) · [Previous v1.3.0 APK](downloads/thakhin-classic-v1.3.0.apk) · [Previous v1.2.9 APK](downloads/thakhin-classic-v1.2.9.apk) · [Previous v1.2.8 APK](downloads/thakhin-classic-v1.2.8.apk) · [Previous v1.2.7 APK](downloads/thakhin-classic-v1.2.7.apk) · [Previous v1.2.6 APK](downloads/thakhin-classic-v1.2.6.apk) · [Previous v1.2.5 APK](downloads/thakhin-classic-v1.2.5.apk) · [Previous v1.2.4 APK](downloads/thakhin-classic-v1.2.4.apk) · [Previous v1.2.3 APK](downloads/thakhin-classic-v1.2.3.apk) · [Previous v1.2.2 APK](downloads/thakhin-classic-v1.2.2.apk) · [Previous v1.2.1 APK](downloads/thakhin-classic-v1.2.1.apk) · [Previous v1.2.0 APK](downloads/thakhin-classic-v1.2.0.apk) · [Previous v1.1.0 APK](downloads/thakhin-classic-v1.1.0.apk) · [Legacy web keyboard](https://jbethang.github.io/jbethang/myanmar-keyboard/)
