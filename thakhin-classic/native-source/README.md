# Thakhin Keyboard Classic 1.3.3

A native Android IME with an original redesigned companion app. Android 8+, same application ID and signing identity as 1.1.0. No account or paid theme purchase. Native typing and exact phrase translation are offline; v1.2.8 optionally uses Google Cloud Translation with the user’s own key, explicit session consent, and the Internet permission.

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


## 1.2.4 — Keyboard tool menu

- Tap the arrow in the suggestion strip to access calculator, quick phrases, voice, clipboard and the grid menu. Both languages use a single compact strip.
- The scrollable menu has 12 original line icons for emoji, speech, clipboard, quick phrases, calculator, Zawgyi/Unicode, one-handed keyboard, translation, themes, floating keyboard, height and settings.
- Clipboard reads only on explicit panel access or tap; manually saved text stays in private preferences, can be removed, and is not collected in the background. Text tools are disabled for passwords and no-personalized-learning editors. Android-marked sensitive clips are not read. Never store OTPs or passwords.
- Quick phrases insert common messages or user-saved selected/copied text.
- Calculator uses a bounded decimal arithmetic parser; select Myanmar or English digits, calculate, and insert the result.
- Offline Zawgyi ⇄ Unicode conversion uses MIT-licensed Rabbit-Java rules; preview the output before inserting, since legacy text can be ambiguous. License in assets.
- Offline translation is a limited 40-pair Myanmar/English phrase table, not arbitrary machine translation. For other text, explicitly select an installed compatible Android text-processing/translation app; no text is automatically transmitted by Thakhin. External providers may require internet.
- One-handed left/right layouts and a draggable floating keyboard (portrait); dock using the floating handle, or restore normal width in Settings. Floating mode/input-window behavior needs physical Android testing.
- Direct height adjustment in the menu; prior theme, emoji, voice, Pali, and swipe features retained.
- Six Java test suites, including 19 new calculator/phrase/conversion assertions. Native build & signing tested; menu/clipboard/floating and voice integration require real-device validation.

## 1.2.5 — English auto spelling

- 76,312 local English entries (SCOWL/Hunspell-derived vocabulary + curated common terms and typo corrections). Typing K offers Keyboard and Kill; hel offers hello and greeting emoji.
- Prefix predictions, single-edit spelling suggestions, common typo autocorrection on space (e.g. teh → the, recieve → receive, keybaord → keyboard); known words and mixed-case text are preserved. Immediate backspace can undo a replacement. Deliberate existing Myanmar/Pali shortcuts remain available.
- Context suggestions after common words (thank → you, good → morning/night/luck), and optional contextual emoji. English spelling correction and emoji predictions have separate Settings toggles; no dictionary learning or text transmission. Password/email/URL/no-suggestions fields are excluded from Roman prediction.
- Enlarged toolbar arrow, shift, delete and Enter glyphs; compact always-visible English waveform mic. Existing 12-tool menu and Myanmar layout retained.
- Lexicon license in assets (SCOWL copyright and applicable notices); common typo correction and ranking rules are original. Seven local Java test suites, including 25 English spelling assertions. Native UI remains subject to physical Android verification.

## 1.2.6 — Myanmar auto spelling

- 44,534 local Burmese entries from the filtered, frequency-ranked myWord MIT unigram dictionary and existing Thakhin phrases. Unicode prefixes are suggested from the longest matching suffix, including unspaced Burmese; examples: မေ → မေတ္တာ, စေ → စေတနာ, နေ → နေကောင်းလား.
- Context suggestions and emoji for common chat phrases, such as အလိုအလျောက် → ပြင်/ပြောင်း/ဖြည့်, ကျေးဇူး → 🙏, ချစ် → ❤️.
- Common explicit spelling errors are suggested (for example မင်ဂလာပါ → မင်္ဂလာပါ, နေကောင်လား → နေကောင်းလား). Space corrects only a small explicit set of whole trailing runs; ambiguous spellings are suggestions only. Immediate Backspace can undo an automatic replacement; arbitrary unspaced Burmese and Pali text are not rewritten automatically.
- Separate Myanmar autocorrect and emoji switches under typing settings; English v1.2.5 features and existing 354-word swipe matcher are preserved. The larger spelling vocabulary is separate from the gesture matcher.
- No typed text transmitted or learned. myWord source attribution and MIT license are in assets; no corpus sentences included. Eight Java suites pass, including 24 Myanmar spelling assertions. Physical Android UI, composition and swipe tests are still needed.

## 1.2.7 — live voice typing and translation apps

- Tap the waveform once to speak. The keyboard requests partial hypotheses, displays the latest transcript as a live preview, and automatically inserts a single final result when the installed Android speech service detects speech has ended. It does not wait for another tap; tapping the waveform again is an optional manual finish. Providers may omit partial results or lack Burmese recognition. A missing or failed final result is not inserted; no duplicate or stale text is committed.
- Speech is canceled when the editor changes, the keyboard is hidden, another typing key is used, or a tool opens. Password and no-personalized-learning fields disable voice. No new network permission, audio recording file or transcript storage. The chosen Android speech provider may use its own network connection; prefer offline speech in Settings where supported.
- Translate uses a selected or explicitly copied preview, with 40 exact Myanmar/English phrase pairs offline. Tap Google Translate to open that installed app; choose another compatible app when needed. A chooser lets you explicitly select the destination. Other apps may require internet and have their own privacy policy. Thakhin does not claim arbitrary offline Myanmar translation or transmit text itself. Copy the translated result in the external app, then paste it into your editor.
- Nine local Java unit suites cover dictation-session preview replacement, final single commit, cancellation and missing provider results along with prior typing features. Physical microphone/endpointer and third-party translation-app tests still require a real Android phone.

## 1.2.8 — live translate

- Open the grid menu → Translate. Choose target (Myanmar, English, Malay, simplified/traditional Chinese, Thai, Arabic, Japanese, Filipino/Tagalog, Hindi, Indonesian, Khmer, Korean, Bengali, Polish, Portuguese, Russian, Spanish, Tamil, Telugu, Turkish, Ukrainian, Urdu and Vietnamese). Type Myanmar or English in the isolated source buffer; the target preview updates within the keyboard. Tap ✓ to insert only the translated text into the active editor or × to discard. It never submits a message or overwrites an existing draft while you type.
- Free offline mode uses the 40 existing Myanmar/English pairs and 18 common phrases in the first 11 additional languages and nine common phrases in the remaining 11. These are exact phrase lookups, not arbitrary machine translation; an unknown phrase is clearly labelled. No network or billing required.
- Optional Google Cloud Translation Basic v2: enter your own restricted API key in Settings → Live Translate. An API key stays in process memory only and may be cleared at any time. In the live composer choose ⋯ → Google Cloud: turn ON and explicitly agree to send only this composer’s text to Google (translation.googleapis.com); cloud is off by default and resets when the composer closes. Requests are debounced, bounded to 320 UTF-16 units, at most 12 requests/2,400 units per session, and stale responses cannot replace the current preview. Google Cloud requires account/API and billing setup; fees may apply. No key or billing supplied by Thakhin. Prefer restricted/quota-limited keys. No logs or history. Password/no-personalized-learning fields are excluded, and switching editors clears the composer.
- For no-key arbitrary text, ⋯ can open the explicitly typed source in installed Google Translate or a compatible translation app; the selected/copied-text tool also remains available. External apps may need internet, and the translated text can be copied back. Cloud protocol: https://cloud.google.com/translate/docs/reference/rest/v2/translate ; API-key security: https://cloud.google.com/docs/authentication/api-keys-best-practices.
- Native build tests cover isolated source composition, known and missing phrase results across target languages, cloud consent, request cap, stale response rejection, discard and one-shot insert. Real handset UI and live cloud calls remain untested without the user’s device/key.

## 1.2.9 — companion Translate and Burmese-first branded settings

- Companion app Home now has a Translate card with text translation, Camera, Photos, and Voice. Choose a target language and type or dictate into an editable source. The free 24-target exact phrase table from v1.2.8 works offline; unknown text can be explicitly opened in Google Translate or another app. Copy exact translation results manually.
- Camera opens the Android camera for a full-resolution photo using a private, grant-only temporary cache URI; Photos opens the system document picker. Review the selected image, then choose explicit OCR/translation-app handoff (or open Google Translate / Lens to their own camera/screenshots screens). No general storage/gallery access, camera permission, or automatically uploaded images. Camera temp file is deleted on discard; a shared file may remain briefly for the selected app and is pruned after 30 minutes/by next app open. Existing gallery photos are never changed. OCR itself is performed by the chosen installed app, not an embedded native OCR engine; no claim of offline Burmese OCR.
- Voice is editable Android speech-recognition transcript, uses an explicit microphone action/permission and a selected speech language, shows partial speech only as available, and stops when Activity pauses. Actual provider availability and supported languages vary by device.
- Companion and keyboard tool panels use original Thakhin indigo/navy, blue/white surfaces, and Burmese-first setting groups, icons and labels. All existing selectable keyboard color themes and settings remain separate and unchanged.
- Android v1.2.9 uses the existing signing certificate; no paid account, OCR/API setup, or key needed for basic companion workflows. Physical camera, third-party image share, microphone, and user interface tests remain pending.

## 1.3.1 — ethnic flag text and themes
Eight original flag images, including their watermarks, are shown locally and form eight new templates in the Ethnic flags theme group (30 total). The default spacebar logo is the selected original flag image; a personal logo can be selected separately. In the companion typing test, custom characters U+E100–U+E107 use inline images, not standard Unicode emoji. In external text editors, the flag panel inserts approximate standard colored emoji plus the Burmese name as text; there is no sticker or flag photo insertion/sharing. No automatic send or extra permissions. Translation camera/photo features are unchanged. Physical UI tests pending.

The eight flag themes have a playful local choice prompt; selecting သခင် unlocks the flag themes on that device. Anyone can select the option or retry. No real identity or eligibility checks, personal information, or payment; all regular themes and flag text remain available.

## 1.3.2 — theme prompt visibility fix
A custom, scrollable dialog now shows the exact question and two large, full-width Burmese buttons. The first dismisses without unlocking; the second persists the local unlock and applies the selected flag theme. No explanatory copy or platform list/message conflict. Device validation pending.

## 1.3.3 — theme details
The prompt uses two lines with question marks, ဗမာ is labeled Burma, the eight built-in flag-theme spacebar logos are 20% smaller, and Manchester United uses the same playful local unlock. Other sport themes, custom logos, the ordinary Myanmar Unicode flag and layouts are unchanged.
