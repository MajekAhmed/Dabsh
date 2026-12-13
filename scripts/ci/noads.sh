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

# The navigation bar belongs to the system: this build used to draw التالي under it, because the
# ad-free frame reserved no bottom inset at all. The check runs against this flavor on purpose.
./gradlew connectedNoAdsDebugAndroidTest $GRADLE_ARGS \
  -Pandroid.testInstrumentationRunnerArguments.class=com.majek.dabsh.NavigationBarClearanceTest
nav_status=$?
[ "$nav_status" -ne 0 ] && status=$nav_status
set -e

echo "===== 5. سجل التطبيق نفسه: أي أثر لمكتبة إعلانات أو موافقة؟ ====="
# The whole device log is full of other apps' ad and consent noise (GMS, SystemUI, Phenotype),
# so this only counts lines from this app's own process. The section is evidence, never a gate:
# if the process is gone by the time we look, it says so instead of pretending.
set +e
adb shell am start -W -n com.majek.dabsh/.MainActivity >/dev/null 2>&1
sleep 6
PID=$(adb shell pidof com.majek.dabsh 2>/dev/null | tr -d '\r')
if [ -n "$PID" ]; then
  echo "PID التطبيق: $PID"
  adb logcat -d --pid="$PID" > /tmp/logcat-noads.txt 2>/dev/null
  HITS=$(grep -icE "mobileads|admob|user ?messaging ?platform|consent" /tmp/logcat-noads.txt 2>/dev/null)
  echo "سطور فيها ذكر إعلانات أو موافقة في سجل التطبيق: ${HITS:-0}"
  grep -iE "mobileads|admob|user ?messaging ?platform|consent" /tmp/logcat-noads.txt 2>/dev/null | head -10
else
  echo "مقدرتش ألاقي عملية التطبيق بعد التشغيل — السجل مش متاح في الرن ده"
  adb logcat -d > /tmp/logcat-noads.txt 2>/dev/null
fi

echo "===== 6. الأذونات اللي التطبيق طلبها فعلًا على الجهاز ====="
PERMS=$(adb shell dumpsys package com.majek.dabsh 2>/dev/null | grep -A6 "requested permissions" | tail -n +2 | tr -d '\r')
if [ -z "$(printf '%s' "$PERMS" | tr -d '[:space:]')" ]; then
  echo "التطبيق مش طالب أي إذن على الإطلاق ✔"
else
  printf '%s\n' "$PERMS"
fi
echo "عدد ذكر android.permission.INTERNET في dumpsys: $(adb shell dumpsys package com.majek.dabsh 2>/dev/null | grep -c 'android.permission.INTERNET')"
set -e

adb pull /sdcard/Download/dabsh-shots-noads shots-noads/ || true
adb exec-out screencap -p > shots-noads/last-screen.png || true
cp /tmp/logcat-noads.txt shots-noads/logcat.txt || true
ls -l shots-noads | head -30
exit "$status"
