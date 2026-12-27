# Thakhin Keyboard Classic v1.2.9 — iPhone / iPad

**[⬇ Mac/Xcode-ready ZIP](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-xcode-v1.2.9.zip)** · [SHA-256 checksum](https://github.com/jbethang/jbethang/raw/refs/heads/gh-pages/thakhin-classic/downloads/thakhin-classic-ios-xcode-v1.2.9.zip.sha256) · [Source on GitHub](https://github.com/jbethang/jbethang/tree/gh-pages/thakhin-classic/ios-source)

> **iOS source package / Xcode development build only.** This ZIP includes the native app, custom keyboard extension, complete offline dictionaries, themes, licenses and tests. It is not a signed IPA, so tapping the ZIP on an iPhone does not install the keyboard. A signed iOS build and public TestFlight/App Store link are not available yet. The Swift core tests, simulator compilation and unsigned iPhone/iPad compilation passed in [GitHub Actions](https://github.com/jbethang/jbethang/actions/runs/52121892325). Physical-device and signing verification remain pending.

## v1.2.9 ပြင်ဆင်ချက်များ

- မြန်မာလို Settings များကို မူရင်း Thakhin logo ၏ အပြာနှင့် အဖြူရောင်ကို အသုံးပြု၍ ပြင်ဆင်ထားသည်။ ပုံမှန်လက်ကွက်နှင့် မူရင်း Theme များ မပြောင်းပါ။
- Thakhin app → ဘာသာပြန် တွင် Camera / Photos မှ ပုံရွေးပြီး Apple Vision ဖြင့် စာသားဖတ်နိုင်သည် (ကိရိယာက ထောက်ပံ့သော ဘာသာစကားများသာ)။ Voice မှ အသံခွင့်ပြုချက်တောင်းပြီး Apple Speech ဖြင့် စာသားပြောင်းနိုင်သည်။ စာသား preview ကို စစ်ပြီး Use this text ကို နှိပ်ပါ။ အသံနှင့် ပုံဖိုင်များကို app မှ မသိမ်းပါ။
- Browser Google Translate handoff တွင် ရည်ရွယ်ဘာသာစကား ရွေးပြီး စာသားကို ကိုယ်တိုင် Paste လုပ်ရန် လိုပါသည်။ Internet လိုနိုင်ပါသည်။ iOS keyboard extension ကိုယ်တိုင် microphone မသုံးနိုင်ပါ။ build အောင်မြင်ပြီး device အစစ်တွင် media လုပ်ဆောင်ချက်များ စမ်းသပ်ရန် လိုပါသည်။

## v1.2.8 ဘာသာပြန်စနစ်

- Thakhin app → Translate ကိုဖွင့်ပါ။ စာရိုက်သို့မဟုတ် Paste လုပ်ပြီး ရည်ရွယ်ထားသည့် ဘာသာစကားရွေးပါ။ Copy text & open Google Translate ကိုနှိပ်၍ browser တွင် Paste လုပ်ပါ။ ရလဒ်ကို မူလ app သို့ ပြန်ကူးနိုင်ပါသည်။
- Internet လိုအပ်ပါသည်။ Keyboard တွင် offline စကားစု ၄၀ ကိုသာ ဘာသာပြန်နိုင်ပြီး Google Translate တွင် ကိုယ်တိုင် Paste လုပ်မှသာ စာသား ပို့မည်ဖြစ်သည်။ API key သို့ Full Access မလိုပါ။

## v1.2.7 ပြင်ဆင်ချက်များ

- iPad မြန်မာစာလုံးနှင့် English အရွယ်အစား၊ လက်ကွက်အမြင့်ကို ချိန်ညှိထားသည်။ Menu → Size မှ တစ်မျိုးချင်း ပြင်နိုင်သည်။
- Voice menu မှ Apple keyboard ကို ရွေးပြီး Apple Dictation သုံးနိုင်သည်။ Thakhin Extension ကိုယ်တိုင် microphone အသုံးမပြုနိုင်ပါ။
- v1.2.6 ကို iPad အစစ်တွင် install ပြီး Messenger စာရိုက်စမ်းသပ်ထားသည်။ v1.2.8 build အောင်မြင်ပြီး အရွယ်အစားအသစ်ကို iPad မှာ ထပ်စမ်းရန် လိုပါသည်။

## မြန်မာလို Download & Install Guide

### ၁။ Download

- အပေါ်က **Direct iOS source ZIP download** ကိုနှိပ်ပြီး ZIP ဖိုင်ကို သိမ်းပါ။
- iOS/iPadOS 16 နှင့်အထက်အတွက် ပြင်ဆင်ထားပါတယ်။ Mac မှာ Xcode 16+ လိုပါတယ်။ ဒီ ZIP တွင် Xcode project အသင့်ပါပြီး XcodeGen / Homebrew မလိုပါ။
- Mac မှာ ZIP ဖြည်ပါ။ ဖိုင်ထဲမှာ Apple signing key သို့မဟုတ် password မပါဝင်ပါ။

### ၂။ Mac မှာ Native App Build ပြုလုပ်ရန်

Mac တွင် Xcode ကို install လုပ်ပြီး Apple Account ဖြင့် Xcode → Settings → Accounts တွင် sign in ဝင်ပါ။ ZIP ဖြည်ထားသည့် folder အတွင်းမှ `ThakhinKeyboard.xcodeproj` ကို နှစ်ချက်နှိပ်ဖွင့်ပါ။ Terminal သို့မဟုတ် XcodeGen မလိုပါ။

ကိုယ်ပိုင် iPad/iPhone မှာ စမ်းသပ်ရန် Apple Account ၏ အခမဲ့ Personal Team သုံးနိုင်ပါတယ်။ အခမဲ့ provisioning သက်တမ်းမှာ ၇ ရက်ဖြစ်ပြီး public install link မဟုတ်ပါ။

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
2. Install Xcode 16+ and sign in with your Apple Account (Xcode → Settings → Accounts).
3. Open the included `ThakhinKeyboard.xcodeproj`. No Homebrew or XcodeGen is needed for this package.
4. Select your Apple development team and automatic signing for both the app and extension. Change the bundle identifiers if needed, keeping the extension identifier under the app identifier.
5. Pair your iPhone/iPad, enable Developer Mode if required for local development, select the target device and Run the **Thakhin** scheme.
6. After installation, enable the extension in Settings → General → Keyboard → Keyboards → Add New Keyboard → Thakhin Keyboard. Switch with the globe button.

The iOS app and extension compiled successfully for simulator and unsigned device builds; physical-device testing remains pending. Some host apps and secure fields decline third-party keyboards. Android-only voice typing, clipboard history, draggable floating keyboard and per-theme photos are not supported in this port. Use Apple system dictation or the host app's paste command where supported.

**Build status:** [GitHub Actions — iOS unsigned CI](https://github.com/jbethang/jbethang/actions/workflows/thakhin-ios.yml). Simulator and unsigned-device artifacts produced by a successful build are for developers; neither is a public signed IPA.

## Official references

- [Apple: Developer accounts and personal-device testing](https://developer.apple.com/help/account/basics/about-your-developer-account/)
- [Apple: Enable Developer Mode](https://developer.apple.com/documentation/xcode/enabling-developer-mode-on-a-device/)
- [Apple: Distributing apps to development devices](https://developer.apple.com/documentation/xcode/distributing-apps-to-your-development-devices)
- [Apple: TestFlight and App Store distribution](https://developer.apple.com/documentation/xcode/distributing-your-app-for-beta-testing-and-releases)
- [XcodeGen](https://github.com/yonaskolb/XcodeGen)
