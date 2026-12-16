#!/bin/bash
set -eu
cd "$(dirname "$0")"
: "${ANDROID_JAR:?Pfad zu android.jar}" "${BUILD_TOOLS:?Android Build Tools}"
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
mkdir "$w/stub" "$w/code" "$w/dex"
compile(){ java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -bootclasspath "$ANDROID_JAR:$BUILD_TOOLS/core-lambda-stubs.jar" "$@"; }
compile -d "$w/stub" stub/Tacho.java
compile -cp "$w/stub" -d "$w/code" src/*.java
(cd "$w/code" && zip -qr "$w/code.jar" .)
"$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --classpath "$w/stub" --output "$w/dex" "$w/code.jar"
"$BUILD_TOOLS/aapt2" compile --dir res -o "$w/res.zip"
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets "$w/res.zip" -o "$w/base.apk"
cp basis/classes.dex "$w/classes.dex"
cp "$w/dex/classes.dex" "$w/classes2.dex"
(cd "$w" && zip -q base.apk classes.dex classes2.dex)
"$BUILD_TOOLS/zipalign" -f 4 "$w/base.apk" "$w/aligned.apk"
"$BUILD_TOOLS/apksigner" sign --ks "${SIGN_DIR:-sign}/release.p12" --ks-pass "file:${SIGN_DIR:-sign}/pass" --out ../TTN-RideLab-2.4.apk "$w/aligned.apk"
"$BUILD_TOOLS/apksigner" verify --verbose ../TTN-RideLab-2.4.apk
