#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
variant=${1:-}
case "$variant" in
  debug|release) ;;
  *) echo "Uso: bash android/build.sh debug|release" >&2; exit 2 ;;
esac
tools="$ANDROID_HOME/build-tools/35.0.0"
platform="$ANDROID_HOME/platforms/android-35/android.jar"
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
mkdir -p "$work/classes" out
apk="out/SpotiWeb-$variant.apk"
cp AndroidManifest.xml "$work/manifest.xml"
flags=(-g:none)
if [[ "$variant" == debug ]]; then
  sed -i 's/package="dev.andersonalarcon.spotiweb"/package="dev.andersonalarcon.spotiweb.debug"/;s/android:label="SpotiWeb"/android:debuggable="true" android:label="SpotiWeb Debug"/' "$work/manifest.xml"
  flags=(-g)
fi
"$tools/aapt2" compile --dir res -o "$work/res.zip"
"$tools/aapt2" link -I "$platform" --manifest "$work/manifest.xml" -o "$work/base.apk" "$work/res.zip"
javac --release 8 -encoding UTF-8 "${flags[@]}" -classpath "$platform" -d "$work/classes" src/*.java
jar cf "$work/code.jar" -C "$work/classes" .
"$tools/d8" "--$variant" --lib "$platform" --min-api 26 --output "$work" "$work/code.jar"
zip -q -j "$work/base.apk" "$work/classes.dex"
"$tools/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"

# Provide an existing keystore locally for repeatable signing across versions.
if [[ -z "${SIGNING_STORE:-}" ]]; then
  echo "Firma temporal de prueba para $variant"
  SIGNING_STORE="$work/test.jks"
  SIGNING_ALIAS=spotiweb
  export SIGNING_PASSWORD="$(openssl rand -hex 24)"
  keytool -genkeypair -keystore "$SIGNING_STORE" -storepass:env SIGNING_PASSWORD \
    -alias "$SIGNING_ALIAS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=SpotiWeb Test"
fi
"$tools/apksigner" sign --ks "$SIGNING_STORE" --ks-key-alias "$SIGNING_ALIAS" \
  --ks-pass env:SIGNING_PASSWORD --out "$apk" "$work/aligned.apk"
"$tools/apksigner" verify --verbose "$apk"
"$tools/zipalign" -c 4 "$apk"
"$tools/aapt" dump badging "$apk" > "$work/info"
grep -F "launchable-activity: name='dev.andersonalarcon.spotiweb.MainActivity'" "$work/info"
if [[ "$variant" == debug ]]; then
  grep -F "application-debuggable" "$work/info"
elif grep -Fq "application-debuggable" "$work/info"; then
  echo "Release permite depuración" >&2
  exit 1
fi
sha256sum "$apk"
