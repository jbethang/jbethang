# Thakhin Keyboard Classic 1.1.0

Native Android IME, rewritten in Java. Android 8+, same application ID and signing identity as Classic 1.0.x. No WebView or network permission, no embedded API key, no remote prediction provider. Android system speech recognition is optional.

- Myanmar and English layouts; globe switch; 123, symbols, emoji; long-press delete.
- 104 local Romanized aliases; candidates locally compose and replace safely. me → မေတ္တာ / mean / နေကောင်းလား. ne, metta, cetana expand on Space. Burmese word completions.
- Myanmar front-vowel input: ေ then န → နေ. Pali stacks: တ then hold တ → တ္တ. မေတ္တာ: ေ, မ, တ, hold တ, ာ. စေတနာ: ေ, စ, တ, န, ာ.
- Themes and native Cyber Matrix ticker, optional dictation with Android-installed speech support.
- The older standalone web typing editor, translation/handwriting/experimental glide and unsupported AI integration were removed from the Android package. The keyboard now uses an ordinary native setup screen.
- Source: native Java, standard Android Gradle project, local dictionary, font and applicable licenses. No release private keys are included.
- Build with an installed Android SDK 35 and Gradle/AGP. Select Android release signing privately if distributing an update.
- Tests: `TypingEngineTest.java` exercises Myanmar, Pali and dictionary behavior; `RomanInputTest.java` exercises the same composition state used by the service, including fallback and password-field behavior.
- Physical Android microphone and keyboard integration still need an actual device test; compilation and unit tests do not certify every phone.
