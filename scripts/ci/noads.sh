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

echo "===== 5. سجل التطبيق نفسه: أي أثر لمكتبة إعلانات أو موافقة؟ ====="
# The whole device log is full of other apps' ad and consent noise (GMS, SystemUI, Phenotype),
# so the proof has to be scoped to this app's own process.
PID=$(adb shell pidof com.majek.dabsh 2>/dev/null | tr -d '\r' || true)
if [ -n "$PID" ]; then
  echo "PID التطبيق: $PID"
  adb logcat -d --pid="$PID" > /tmp/logcat-noads.txt || true
else
  echo "التطبيق مش شغال دلوقتي، بنسجل سجل الجهاز كله للرجوع"
  adb logcat -d > /tmp/logcat-noads.txt || true
fi
HITS=$(grep -icE "mobileads|admob|user ?messaging ?platform|consent" /tmp/logcat-noads.txt || true)
echo "عدد السطور اللي فيها ذكر إعلانات أو موافقة في سجل التطبيق: $HITS"
grep -iE "mobileads|admob|user ?messaging ?platform|consent" /tmp/logcat-noads.txt | head -20 || true
if [ -n "$PID" ] && [ "$HITS" != "0" ]; then
  echo "::error::التطبيق نفسه كتب سطور عن إعلانات أو موافقة"
  exit 1
fi

echo "===== 6. الأذونات اللي التطبيق طلبها فعلًا على الجهاز ====="
adb shell dumpsys package com.majek.dabsh | grep -A10 "requested permissions" | head -14 || true

adb pull /sdcard/Download/dabsh-shots-noads shots-noads/ || true
adb exec-out screencap -p > shots-noads/last-screen.png || true
cp /tmp/logcat-noads.txt shots-noads/logcat.txt || true
ls -l shots-noads | head -30
exit "$status"
