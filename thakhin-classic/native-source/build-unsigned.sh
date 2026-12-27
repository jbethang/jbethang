#!/usr/bin/env bash
set -euo pipefail
: "${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT to your Android SDK}"
: "${ECJ_JAR:?Set ECJ_JAR to the Eclipse Java Compiler jar}"
T="$ANDROID_SDK_ROOT/build-tools/35.0.0"
J="$ANDROID_SDK_ROOT/platforms/android-35/android.jar"
mkdir -p build/classes build/dex build/testclasses
java -jar "$ECJ_JAR" -source 1.8 -target 1.8 -proc:none -bootclasspath "$J:$T/core-lambda-stubs.jar" -d build/classes $(find app/src/main/java -name '*.java')
java -jar "$ECJ_JAR" -source 1.8 -target 1.8 -proc:none -bootclasspath "$J:$T/core-lambda-stubs.jar" -classpath build/classes -d build/testclasses tests/*.java
java -cp build/classes:build/testclasses org.thakhin.keyboard.TypingEngineTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.RomanInputTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.ThemePaletteTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.ExtraInputTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.MyanmarSwipeTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.KeyboardToolsTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.EnglishSpellingTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.MyanmarSpellingTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.DictationTranscriptTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.LiveTranslationTest
java -cp build/classes:build/testclasses org.thakhin.keyboard.TranslateCaptureStoreTest
"$T/aapt2" compile --dir app/src/main/res -o build/resources.zip
"$T/aapt2" link -I "$J" --manifest app/src/main/AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 34 -A app/src/main/assets -o build/base.apk build/resources.zip
(cd build/classes && zip -q -r ../classes.jar .)
"$T/d8" --release --min-api 26 --lib "$J" --output build/dex build/classes.jar
cp build/base.apk build/unsigned.apk
(cd build/dex && zip -q -0 ../unsigned.apk classes.dex)
"$T/zipalign" -f 4 build/unsigned.apk build/thakhin-classic-unsigned.apk
echo "Unsigned APK: build/thakhin-classic-unsigned.apk. Sign privately before distributing."
