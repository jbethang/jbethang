# Contributing to Thakhin Keyboard Classic

Community bug reports and improvements are welcome.

1. Open a GitHub issue with the app version, Android version and a reproducible example. Do not include passwords, private messages or real voice recordings.
2. Fork the public repository, choose the `gh-pages` branch, and work in `thakhin-classic/native-source/`.
3. Make a focused change. Preserve Unicode order, language switching, offline suggestions, and password-field privacy.
4. Run `TypingEngineTest`, `RomanInputTest` `ThemePaletteTest` and `ExtraInputTest`; compile the unsigned Android APK. If possible, test on a real phone and describe what passed.
5. Open a pull request to the `gh-pages` branch. Include screenshots for visible changes and your test results.

Never commit release signing keys, passwords, API keys, user typing data, or third-party artwork you lack permission to redistribute. Theme colors and patterns should be original. The Myanmar3 layout and Noto font retain their included license terms. Contributions require maintainer review; this guide does not automatically grant a different license to existing third-party assets.
