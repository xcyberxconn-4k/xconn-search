#!/bin/bash
# Build Xconn Search prototype APK (manual aapt2 + javac + d8 + zipalign + apksigner)
set -euo pipefail
cd "$(dirname "$0")"
JAVA_HOME="${JAVA_HOME:-$HOME/workspace/xconntube/tools/jdk17}"
BT="${BT:-$HOME/workspace/xconntube/tools/build-tools}"
ANDROID_JAR="${ANDROID_JAR:-$PWD/tools/android-34/android.jar}"
KEYSTORE="${KEYSTORE:-$HOME/workspace/xconntube/signing/xconntube-release.keystore}"
KS_PASS_FILE="${KS_PASS_FILE:-$HOME/workspace/xconntube/signing/keystore-password.txt}"
export JAVA_HOME PATH="$JAVA_HOME/bin:$PATH"

rm -rf build && mkdir -p build/classes build/dex ../dist

# 1. Compile resources
"$BT/aapt2" compile --dir res -o build/res.zip

# 2. Link resources + manifest + assets -> unsigned APK skeleton + R.java
"$BT/aapt2" link \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  -A assets \
  --java build/gen \
  -o build/unsigned.apk \
  build/res.zip

# 3. Compile Java (source/target 8 for old ART)
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d build/classes \
  $(find src build/gen -name '*.java') 2>&1 | grep -v 'bootstrap class path' || true

# 4. Dex
"$BT/d8" --lib "$ANDROID_JAR" --min-api 24 --output build/dex \
  $(find build/classes -name '*.class')

# 5. Add classes.dex to APK
cd build && zip -q unsigned.apk -j dex/classes.dex && cd ..

# 6. Align + sign (password read from file, never printed)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
KS_PASS="$(cat "$KS_PASS_FILE")"
"$BT/apksigner" sign \
  --ks "$KEYSTORE" --ks-key-alias xconntube \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --out ../dist/XconnSearch-arm.apk build/aligned.apk
unset KS_PASS

# 7. Verify
"$BT/apksigner" verify --verbose ../dist/XconnSearch-arm.apk
"$BT/zipalign" -c 4 ../dist/XconnSearch-arm.apk && echo "zipalign OK"
"$BT/aapt2" dump badging ../dist/XconnSearch-arm.apk
ls -lh ../dist/XconnSearch-arm.apk
sha256sum ../dist/XconnSearch-arm.apk
