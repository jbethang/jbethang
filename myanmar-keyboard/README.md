# Thakhin Keyboard · v5.0.0

[Open Web Keyboard](https://jbethang.github.io/jbethang/myanmar-keyboard/) · [Download Android APK](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/myanmar-keyboard/downloads/thakhin-keyboard-v5.0.0.apk)

The native Android release contains a simple Unicode input method for direct typing in messaging apps (Messenger, WhatsApp and other standard input fields), plus an offline setup/editor app. Android 8+.

1. Download and install the APK; Android may ask you to allow installation from your chosen browser.
2. Open **Thakhin Keyboard**. Tap **Enable Keyboard**, turn on Thakhin in Android's input method settings, and read Android's keyboard warning. Tap **Select Keyboard** and select Thakhin.
3. Open any text field. Tap မြန်မာ, EN or 123 for language/layout. The keyboard chooses a numeric layout for phone/number fields and English for email/URL/password fields. Bottom globe toggles Myanmar ↔ English. The top keyboard icon opens the Android system input method picker. Keyboard colors follow system light/dark mode. Myanmar composition normalizes common combining-mark order and leading visual vowels.
4. Type Unicode using keys. Type the base consonant before combining marks. The Android system keyboard is intentionally simple: no app Internet permission or typing telemetry. Microphone permission is requested only when the user chooses optional voice typing; recognition depends on the installed provider and Myanmar language support. The provider may process audio remotely.

The web app includes Myanmar, English, additional script palettes, Unicode code-point insertion, themes and local suggestions. Optional voice typing and explicit Google Translate handoff are in the app editor. Emoji, Cyber Matrix theme and Clear All with undo are included. Voice and translation may need internet or a local speech language pack; standard typing works offline. Use the web app on iPhone/iPad/Mac/Windows, or install as a web app where supported. The iOS web app cannot become a global keyboard, and an Android APK cannot install on iOS.

Android APK v5.0.0 is signed with the same key as v1.1.0. A physical phone install and Messenger/WhatsApp integration test remain to be verified. SHA-256: 1714a0c08340bf0c37e544aa35fb7b787ff2ed12400f55501d0557f661c2c2e7.
Noto Sans Myanmar is distributed under SIL OFL 1.1 (FONT-LICENSE.txt).


[iOS keyboard extension source](ios-source/) for Xcode, not a signed IPA. iOS requires Apple development signing before the keyboard appears in Settings. No Full Access requested.


## Myanmar layout attribution
The mobile Myanmar layout is adapted from [Myanmar3 (SIL) v1.7.5](https://keyman.com/keyboards/sil_myanmar_my3), MIT License, Copyright (c) 2015-2025 SIL Global. See MYANMAR3-LICENSE.txt. This app uses a separate, simplified composition engine, not the complete Keyman engine. Type ေ before the base consonant; use Shift for additional letters. Keyboard app and layout have independent Thakhin branding. The source and release are not affiliated with TTKeyboard or Gboard.


Native keyboard 🎙 uses the installed Android speech service and stops when the input view closes. Translation is opened explicitly from the editor, not from silently read chat text. The Cyber Matrix marquee displays fixed decorative Myanmar characters/digits, never typed data. Emoji inserts Unicode text; image sticker insertion is not universal or included. Logo uses the user-supplied MTC artwork; no affiliation is asserted.


## v5.0.0
- Tap a theme in the Android setup/editor to synchronize the actual keyboard template (Cyber Matrix has an animated decorative marquee).
- English offline shortcuts at word boundaries: hi + Space → hello; ne + Space → နေကောင်းလား; gm, gn, ty, thx, mgl, kzt. Disabled in sensitive email/URL/password fields.
- Experimental English glide typing: h-e-l-o can match hello from a small on-device dictionary; not a full neural swipe engine.
- Native microphone prompts for Android permission if needed, and uses the installed speech provider with online recognition allowed if no offline pack exists. Voice is not guaranteed in every language/device. No API key is required or embedded.
- Public license and signature verification: downloads/LICENSE-AND-SIGNING.txt. Key is private.
