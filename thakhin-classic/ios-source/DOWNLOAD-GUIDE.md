# Thakhin Keyboard Classic v1.2.6 — iPhone / iPad

**[⬇ Direct iOS source ZIP download](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-source-v1.2.6.zip)** · [SHA-256 checksum](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-source-v1.2.6.zip.sha256) · [Source on GitHub](https://github.com/jbethang/jbethang/tree/gh-pages/thakhin-classic/ios-source)

> **iOS source package / Xcode development build only.** This ZIP includes the native app, custom keyboard extension, complete offline dictionaries, themes, licenses and tests. It is not a signed IPA, so tapping the ZIP on an iPhone does not install the keyboard. A signed iOS build and public TestFlight/App Store link are not available yet. Native compilation and physical-device verification remain pending.

## မြန်မာလို Download & Install Guide

### ၁။ Download

- အပေါ်က **Direct iOS source ZIP download** ကိုနှိပ်ပြီး ZIP ဖိုင်ကို သိမ်းပါ။
- iOS/iPadOS 16 နှင့်အထက်အတွက် ပြင်ဆင်ထားပါတယ်။ Mac မှာ Xcode 16+၊ XcodeGen လိုပါတယ်။
- Mac မှာ ZIP ဖြည်ပါ။ ဖိုင်ထဲမှာ Apple signing key သို့မဟုတ် password မပါဝင်ပါ။

### ၂။ Mac မှာ Native App Build ပြုလုပ်ရန်

Mac တွင် Xcode ကို install လုပ်ပြီး Apple Account ဖြင့် Xcode → Settings → Accounts တွင် sign in ဝင်ပါ။ XcodeGen မရှိသေးပါက Homebrew တင်ထားသော Mac တွင်:

```bash
brew install xcodegen
```

ZIP ဖြည်ထားသည့် `Thakhin-Keyboard-iOS-v1.2.6` folder ကို Terminal ဖြင့်ဖွင့်ပြီး:

```bash
bash prepare.sh
open ThakhinKeyboard.xcodeproj
```

1. Xcode မှာ **Thakhin** scheme ကိုရွေးပါ။
2. **Thakhin** နှင့် **ThakhinExtension** targets နှစ်ခုစလုံး၏ Signing & Capabilities တွင် Automatically manage signing ဖွင့်ပြီး မိမိ Apple Team ကိုရွေးပါ။ လိုအပ်ပါက app bundle identifier နှင့် ၎င်း၏ prefix ပါသော extension identifier ကို မိမိ Team အတွက် unique ဖြစ်အောင် ပြင်ပါ။
3. iPhone/iPad ကို Mac နှင့်ချိတ်ပြီး ယုံကြည်မှုအတည်ပြုချက်များကို ဖုန်းမှာ လုပ်ဆောင်ပါ။
4. Xcode က Developer Mode တောင်းလျှင် Settings → Privacy & Security → Developer Mode တွင် ဖွင့်ပါ။ ဖုန်းပေါ်ရှိ လမ်းညွှန်ချက်အတိုင်း restart နှင့် confirmation ပြုလုပ်ပါ။
5. Xcode မှာ ချိတ်ထားတဲ့ device ကိုရွေးပြီး **Run** နှိပ်ပါ။ Apple Account နှင့် signing အခြေအနေမှန်ကန်ပြီး build အောင်မြင်မှသာ app install လုပ်နိုင်ပါမယ်။

### ၃။ iPhone / iPad မှာ Keyboard ဖွင့်ရန်

Signed Thakhin app သွင်းပြီးမှ:

1. App ကိုဖွင့်ပါ။
2. Settings → General → Keyboard → Keyboards → Add New Keyboard သို့သွားပါ။
3. **Thakhin Keyboard** ကိုရွေးပါ။
4. Notes သို့မဟုတ် Messages ကဲ့သို့ keyboard extension ခွင့်ပြုသည့် app တစ်ခုဖွင့်ပြီး globe (🌐) ကိုနှိပ်၍ Thakhin Keyboard ပြောင်းပါ။
5. Full Access ဖွင့်ရန်မလိုပါ။ Keyboard အတွင်းရှိ › မြှား → grid menu မှ Settings, Themes, Calculator နှင့် အခြား tools များကို သုံးနိုင်ပါတယ်။

### ၄။ Public iOS App Download

iPhone တစ်လုံးတည်းနဲ့ တိုက်ရိုက် native app install လုပ်နိုင်ရန် Apple Developer Program နှင့် သင့်လျော်သော signed release/TestFlight ဖြန့်ချိမှုလိုအပ်ပါတယ်။ အခု ZIP ဟာ developer source package ပဲဖြစ်ပါတယ်။ Android APK ကို iPhone မှာ install မလုပ်နိုင်ပါ။

## English quick guide

1. Download and unzip the source package on a Mac.
2. Install Xcode 16+ and XcodeGen (`brew install xcodegen`).
3. Inside the extracted folder, run `bash prepare.sh` and `open ThakhinKeyboard.xcodeproj`.
4. Select your Apple development team and automatic signing for both the app and extension. Change the bundle identifiers if needed, keeping the extension identifier under the app identifier.
5. Pair your iPhone/iPad, enable Developer Mode if required for local development, select the target device and Run the **Thakhin** scheme.
6. After installation, enable the extension in Settings → General → Keyboard → Keyboards → Add New Keyboard → Thakhin Keyboard. Switch with the globe button.

The iOS implementation is not yet compiled or verified on a physical device. Some host apps and secure fields decline third-party keyboards. Android-only voice typing, clipboard history, draggable floating keyboard and per-theme photos are not supported in this port. Use Apple system dictation or the host app's paste command where supported.

**Build status:** [GitHub Actions — iOS unsigned CI](https://github.com/jbethang/jbethang/actions/workflows/thakhin-ios.yml). Simulator and unsigned-device artifacts produced by a successful build are for developers; neither is a public signed IPA.

## Official references

- [Apple: Developer accounts and personal-device testing](https://developer.apple.com/help/account/basics/about-your-developer-account/)
- [Apple: Enable Developer Mode](https://developer.apple.com/documentation/xcode/enabling-developer-mode-on-a-device/)
- [Apple: Distributing apps to development devices](https://developer.apple.com/documentation/xcode/distributing-apps-to-your-development-devices)
- [Apple: TestFlight and App Store distribution](https://developer.apple.com/documentation/xcode/distributing-your-app-for-beta-testing-and-releases)
- [XcodeGen](https://github.com/yonaskolb/XcodeGen)
