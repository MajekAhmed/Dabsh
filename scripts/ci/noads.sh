#!/usr/bin/env bash
# Proves the ads-off build is off, from the APK inwards and then on a real emulator.
#
# Two layers: the artifact is inspected before it is ever installed (no INTERNET permission, no
# AdMob app id, no ads or consent classes in the dex), and then the app runs and the test
# asserts there is no banner node on any screen. The logcat is kept as a third witness.
set -uo pipefail

GRADLE_ARGS="--no-daemon"

./gradlew assembleNoAdsDebug assembleNoAdsDebugAndroidTest $GRADLE_ARGS || exit 1

bash scripts/ci/noads-apk-check.sh app/build/outputs/apk/noAds/debug/app-noAds-debug.apk || exit 1

adb shell settings put global hide_error_dialogs 1 || true
adb logcat -c || true
mkdir -p shots-noads

echo "===== 4. التشغيل على المحاكي ====="
set +e
./gradlew connectedNoAdsDebugAndroidTest $GRADLE_ARGS \
  -Pandroid.testInstrumentationRunnerArguments.class=com.majek.dabsh.AdsOffTest
status=$?
set -e

echo "===== 5. سجل الجهاز: أي أثر لمكتبة إعلانات أو موافقة؟ ====="
adb logcat -d > /tmp/logcat-noads.txt || true
HITS=$(grep -icE "mobileads|admob|user ?messaging ?platform|consent" /tmp/logcat-noads.txt || true)
echo "عدد السطور اللي فيها ذكر إعلانات أو موافقة: $HITS"
grep -iE "mobileads|admob|user ?messaging ?platform|consent" /tmp/logcat-noads.txt | head -20 || true

echo "===== 6. الأذونات اللي التطبيق طلبها فعلًا على الجهاز ====="
adb shell dumpsys package com.majek.dabsh | sed -n '/requested permissions/,/install permissions/p' | head -20 || true

adb pull /sdcard/Download/dabsh-shots-noads shots-noads/ || true
adb exec-out screencap -p > shots-noads/last-screen.png || true
cp /tmp/logcat-noads.txt shots-noads/logcat.txt || true
ls -l shots-noads | head -30
exit "$status"
