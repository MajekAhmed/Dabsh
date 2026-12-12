#!/usr/bin/env bash
# The artifact itself has to be clean before anything is installed.
#
# Three things are checked on the built APK: no INTERNET permission, no AdMob application id in
# the manifest, and no ads or consent classes anywhere in the dex. This is the difference
# between "the flag is false" and "the SDK is not in the app".
set -euo pipefail

APK="${1:-app/build/outputs/apk/noAds/debug/app-noAds-debug.apk}"
SDK_ROOT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
AAPT2="$(ls "$SDK_ROOT"/build-tools/*/aapt2 | sort -V | tail -1)"

echo "===== 1. الحزمة والأذونات في المانيفست ====="
"$AAPT2" dump badging "$APK" | grep -E "^package:|uses-permission" || true
if "$AAPT2" dump badging "$APK" | grep -q "uses-permission: name='android.permission.INTERNET'"; then
  echo "::error::النسخة دي لسه بتطلب إذن الإنترنت"
  exit 1
fi
echo "مفيش إذن إنترنت ✔"

echo "===== 2. مدخلات AdMob في المانيفست ====="
if "$AAPT2" dump xmltree --file AndroidManifest.xml "$APK" | grep -q "com.google.android.gms.ads.APPLICATION_ID"; then
  echo "::error::لسه فيه AdMob application id في المانيفست"
  exit 1
fi
echo "مفيش AdMob application id ✔"

echo "===== 3. كلاسات الإعلانات والموافقة في الديكس ====="
rm -rf /tmp/dexcheck && mkdir -p /tmp/dexcheck
unzip -o -q "$APK" 'classes*.dex' -d /tmp/dexcheck
ADS_CLASSES=$(cat /tmp/dexcheck/classes*.dex | strings | grep -c "com/google/android/gms/ads" || true)
UMP_CLASSES=$(cat /tmp/dexcheck/classes*.dex | strings | grep -c "com/google/android/ump" || true)
echo "مراجع Google Mobile Ads: $ADS_CLASSES"
echo "مراجع UMP consent: $UMP_CLASSES"
if [ "$ADS_CLASSES" != "0" ] || [ "$UMP_CLASSES" != "0" ]; then
  echo "::error::فيه كود إعلانات أو موافقة جوه الأبك"
  exit 1
fi
echo "مفيش أي كود إعلانات ولا موافقة جوه الأبك ✔"
