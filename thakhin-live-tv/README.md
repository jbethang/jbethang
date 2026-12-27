# Thakhin Live TV — v0.1.0 beta
A bilingual independent football viewing companion for Android 8+. This is a directory of official providers, not a broadcaster. Playback happens in the provider's app or browser, according to the provider's rights and terms.

- Selected free live sources: FIFA+ on DAZN (free account may be required), RTMKlik, UEFA.tv and the AFC official YouTube channel.
- Premier League archive, official highlights and fixture/results links. Malaysia Premier League live games are licensed to Astro; paid access may be required. No unauthorized streams, access circumvention or embedded secret keys.
- Burmese / English preferences, local favorites, source search and category filters.
- AI tab prepares a football match analysis prompt for ChatGPT; the user chooses to copy and paste it. It does not invoke an AI API or provide automatically generated predictions.
- Chat tab opens official broadcaster channels; live chat is only available when the broadcaster enables it. No standalone Thakhin chat backend is deployed. A separate HTTPS backend with authenticated accounts, moderation, abuse reporting, rate limits and retention controls is required before enabling a public chat room.
- No login, tracking, microphone or storage permissions in the companion app. Favorites/language stored on the device; external services have their own terms.
- Build with Android platform 35, Android build tools and ECJ: set ANDROID_JAR, ANDROID_BUILD_TOOLS, ECJ_JAR and run ./build.sh. Sign build/aligned.apk with your private release key. Keys are not part of this archive. 
- Tested: native compilation, APK alignment and signature; source filtering and prompt checks. Physical-device playback and live chat have not been tested.

Official rights: https://www.premierleague.com/en/media/broadcasters
FIFA+ transition: https://inside.fifa.com/organisation/media-releases/fifa-plus-dazn-global-home-of-football
