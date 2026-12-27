> **Latest Classic iOS project:** [Thakhin Keyboard Classic v1.2.6](../../thakhin-classic/ios-source/README.md). This directory is the older experimental iOS source.

# Thakhin Keyboard iOS source (not signed or compiled)
This project contains a minimal offline iPhone/iPad custom keyboard extension, with Myanmar, English and number layouts, native text insertion, backspace, return and globe switch. RequestsOpenAccess is false; no Full Access or microphone permission is needed. Some secure fields and apps do not permit third-party keyboards; iOS uses its system keyboard there.

A Mac with Xcode and Apple signing is required. No Mac/Xcode was available for compilation or a device test. Android APK files cannot install on iPhone or iPad.

1. On a Mac, install Xcode and XcodeGen (see https://github.com/yonaskolb/XcodeGen). Open Terminal in this ios-source folder and run `xcodegen generate`.
2. Open ThakhinKeyboard.xcodeproj. In Signing & Capabilities, select your Apple development team for both Thakhin and ThakhinExtension; choose unique bundle IDs if the current IDs are unavailable.
3. Run the Thakhin app on the iPhone or iPad, following Xcode's developer signing prompts.
4. On the device go to Settings → General → Keyboard → Keyboards → Add New Keyboard → Thakhin. Switch using the globe key. The keyboard cannot enable itself.

Source is not an IPA and is not published to the App Store/TestFlight. Apple documentation: https://developer.apple.com/documentation/UIKit/creating-a-custom-keyboard.

Myanmar layout adapts SIL Myanmar3 (MIT). See ../MYANMAR3-LICENSE.txt. Source not compiled or signed on a Mac. No Full Access required.

The iOS extension does not include microphone recognition or image stickers; use iOS's system dictation or the companion web app where supported.