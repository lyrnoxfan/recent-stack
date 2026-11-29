#!/usr/bin/env bash
# Build + sign the RecentStack LSPosed module.
# Requirements: JDK, Android SDK (android.jar + build-tools: dx, aapt, zipalign, apksigner, keytool).
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; cd "$HERE"
NAME="RecentStack"
AJ="${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
BT="${BUILD_TOOLS:-/usr/lib/android-sdk/build-tools/29.0.3}"
KS="${KEYSTORE:-keystore.jks}"; KSP="${KS_PASS:-androidpass}"; ALIAS="${KS_ALIAS:-$(basename "$PWD")}"

rm -rf build && mkdir -p build/classes build/dexin releases
javac -source 8 -target 8 -bootclasspath "$AJ" -d build/classes $(find src stub -name '*.java')
cp -r build/classes/com build/dexin/
"$BT/dx" --dex --output="build/classes.dex" build/dexin
"$BT/aapt" package -f -M AndroidManifest.xml -I "$AJ" -A assets -F build/unsigned.apk
( cd build && "$BT/aapt" add unsigned.apk classes.dex >/dev/null )
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias "$ALIAS" -keyalg RSA -keysize 2048 -validity 10000     -storepass "$KSP" -keypass "$KSP" -dname "CN=$NAME" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$KSP" --key-pass "pass:$KSP" --out "releases/$NAME.apk" build/aligned.apk
echo "Built: releases/$NAME.apk"
