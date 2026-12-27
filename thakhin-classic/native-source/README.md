# Thakhin Keyboard Classic 1.2.3

A native Android IME with an original redesigned companion app. Android 8+, same application ID and signing identity as 1.1.0. No direct Internet permission and no account or paid theme purchase.

- Home, Themes and Settings pages; 22 free offline native theme previews in Everyday, Heritage, Cosmos, Sport and Cozy groups. Themes use original colors and lightweight geometric Canvas patterns, with no copied third-party theme artwork or club logos.
- Shared palette between gallery and actual keyboard, compact waveform voice button, one globe language switch, standard 123 controls and blank spacebar except original fan badges for five football themes.
- Adjustable English 48–64 dp key height (default 56); Myanmar uses four compact rows; Myanmar digit row first when typing Myanmar, Arabic digits on the next row. Symbol panel accessible after 123.
- Myanmar and English typing, emoji, Pali stacked consonants, long-press delete, optional sound/haptic feedback.
- Front vowel ေ then န → နေ; ကဏ္ဍာ: က, ဏ, ္, ဍ, ာ; ခန္ဓာ: ခ, န, ္, ဓ, ာ. ဍ and stacking key on the main layout; 108 local aliases and Pali suggestions.
- Previous Cyber Matrix ticker and branding/status words removed from the keyboard. New voice icon preserves the 1.1.0 Android speech recognition implementation. Speech depends on phone service, permission and language support.
- Source includes a standard Gradle project and manual unsigned build script. Never distribute private signing keys. Unit tests cover the real native typing and Roman composition code plus theme contrast/height/migration. Actual Android UI and microphone testing of this version still needs a physical device.

## 1.2.3

- Grouped Home and Settings cards, actual preference controls and original icons.
- Larger Myanmar glyphs (26 sp default, adjustable 20–30 sp) with visual-bounds fitting and compact rows.
- Import a local image per theme for the spacebar; PNG/JPEG via the Android document picker, stored privately and never uploaded. Imported images are not bundled in the app.
- Unicode Emoji 18.0 catalog: 3,972 fully qualified sequences/components, 10 categories and paged emoji panel. Actual glyph availability depends on the Android emoji font. Unicode license included in assets.
- Offline English glide typing is optional (enabled by default); local word matcher, candidate choices, no network or recording. Myanmar and Pali tap input preserved; Shift reveals rare characters. Real device gesture and image-picker test still pending.

## Myanmar glide and compact layout

- Myanmar standard four-row keyboard (three letter rows plus spacebar), Shift page for stacked Paḷi characters, additional characters through 123 → symbols → မြန်မာ. One globe.
- One suggestion strip: tap the arrow to show tools, including voice. Dynamic word completions from 354 local words and phrases.
- Myanmar and English swipe with an on-screen trace and candidate choices; uses local lexicons, including front-vowel and stacked forms. No network access. Input gestures and new layout still need real-device validation.
