#!/usr/bin/env bash
# Watch Drawer — build sideload signé release en une commande (sans Gradle).
# WD_DEBUG=1 pour un build debug explicite ; sinon clé release obligatoire.
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="$HOME/workspace/tools/jdk17"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$HOME/workspace/tools/android-sdk"
BT="$SDK/build-tools/35.0.0"
ANDROID_JAR="$SDK/platforms/android-35/android.jar"
OUT=build
VERSION_CODE=182
VERSION_NAME=1.8.2
APK="WatchDrawer-${VERSION_NAME}.apk"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml --java "$OUT/gen" \
  --min-sdk-version 26 --target-sdk-version 35 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  -A assets "$OUT/res.zip"

find src "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -source 17 -target 17 -cp "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"

"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')

cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ "${WD_DEBUG:-0}" = "1" ]; then
  if [ ! -f debug.keystore ]; then
    keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
      -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Watch Drawer Debug,O=Vincent,C=FR" >/dev/null 2>&1
  fi
  "$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
    --out "$APK" "$OUT/aligned.apk"
  echo "ATTENTION : APK signé DEBUG (WD_DEBUG=1), ne pas livrer ni publier."
else
  # Signature release directe : mot de passe lu depuis son fichier dans
  # une variable d'environnement éphémère, jamais affiché ni en argument.
  KS="${WD_KEYSTORE:?Set WD_KEYSTORE to your release keystore path}"
  KS_PASS_FILE="${WD_KEYSTORE_PASS_FILE:?Set WD_KEYSTORE_PASS_FILE to your keystore password file}"
  if [ ! -f "$KS" ] || [ ! -f "$KS_PASS_FILE" ]; then
    echo "Clé release introuvable : build arrêté (pas de repli debug silencieux)." >&2
    exit 1
  fi
  WD_KS_PASS="$(cat "$KS_PASS_FILE")"
  export WD_KS_PASS
  "$BT/apksigner" sign --ks "$KS" --ks-key-alias watchdrawer \
    --ks-pass env:WD_KS_PASS --key-pass env:WD_KS_PASS \
    --out "$APK" "$OUT/aligned.apk"
  unset WD_KS_PASS
  # Vérification du certificat contre la référence release connue.
  EXPECTED="d1fe8773d5b923e331a1ced71db5a2c53158dedd912f04572f994f603888d16b"
  ACTUAL="$("$BT/apksigner" verify --print-certs "$APK" \
    | grep -i "SHA-256 digest" | head -1 | sed 's/.*: //' | tr -d '[:space:]')"
  if [ "$ACTUAL" != "$EXPECTED" ]; then
    echo "Certificat inattendu : $ACTUAL (attendu $EXPECTED)" >&2
    exit 1
  fi
  echo "Signature release vérifiée (certificat $ACTUAL)."
fi
"$BT/apksigner" verify --verbose "$APK" | head -5
ls -lh "$APK"
