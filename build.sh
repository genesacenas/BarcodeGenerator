#!/usr/bin/env bash
# Builds a debug-signed APK with the raw Android SDK tools. No Gradle.
set -e
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
BT="$SDK/build-tools/$(ls "$SDK/build-tools" | sort -V | tail -1)"
JAR="$SDK/platforms/$(ls "$SDK/platforms" | sort -V | tail -1)/android.jar"

rm -rf build && mkdir -p build/obj build/dex build/res
"$BT/aapt2" compile --dir res -o build/res
"$BT/aapt2" link -o build/app.unsigned.apk -I "$JAR" --manifest AndroidManifest.xml \
  --min-sdk-version 29 --target-sdk-version 33 build/res/*.flat
javac -source 8 -target 8 -bootclasspath "$JAR" -d build/obj $(find src -name '*.java')
"$BT/d8" --lib "$JAR" --min-api 29 --output build/dex $(find build/obj -name '*.class')
(cd build/dex && zip -q ../app.unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/app.unsigned.apk build/app.aligned.apk
[ -f debug.keystore ] || keytool -genkey -v -keystore debug.keystore -alias debug \
  -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android \
  -dname "CN=Debug" >/dev/null 2>&1
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out build/BarcodeGenerator.apk build/app.aligned.apk
echo "Built: build/BarcodeGenerator.apk"
