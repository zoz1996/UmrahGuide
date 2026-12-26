#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
src="$PWD/app/src/main"
: "${ANDROID_HOME:?Set ANDROID_HOME to your SDK directory}"
: "${ECJ_JAR:?Set ECJ_JAR to the absolute path to ecj-3.39.0.jar}"
tools="${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}"
api="${ANDROID_JAR:-$ANDROID_HOME/platforms/android-35/android.jar}"
export PATH="$tools:$PATH"
mkdir -p build
cd build
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/classes" "$work/dex"
sed 's/ android:versionCode=/ package="com.zaid.umrahguide.debug" android:versionCode=/;s/android:name=".Guide"/android:name="com.zaid.umrahguide.Guide"/' "$src/AndroidManifest.xml" > "$work/AndroidManifest.xml"
java -jar "$ECJ_JAR" -1.8 -proc:none -nowarn -bootclasspath "$api:$tools/core-lambda-stubs.jar" -d "$work/classes" "$src/java/com/zaid/umrahguide/Guide.java"
d8 --min-api 26 --lib "$api" --output "$work/dex" "$work"/classes/com/zaid/umrahguide/*.class
aapt2 compile --dir "$src/res" -o "$work/res.zip"
aapt2 link -o "$work/base.apk" -I "$api" --manifest "$work/AndroidManifest.xml" -A "$src/assets" "$work/res.zip"
zip -qj "$work/base.apk" "$work/dex/classes.dex"
zipalign -f 4 "$work/base.apk" "$work/aligned.apk"
umask 077
if [ ! -f debug.p12 ]; then
 openssl rand -hex 24 > pass.txt
 keytool -genkeypair -keystore debug.p12 -storepass:file pass.txt -alias debug -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Local Test"
fi
apksigner sign --ks debug.p12 --ks-pass file:pass.txt --v4-signing-enabled false --out UmrahGuide-debug.apk "$work/aligned.apk"
apksigner verify --verbose UmrahGuide-debug.apk
