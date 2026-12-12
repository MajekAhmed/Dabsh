#!/usr/bin/env bash
# Runs the inset tests on Android 16 twice: gesture navigation, then three-button navigation.
set -uo pipefail

adb shell settings put global hide_error_dialogs 1 || true
adb shell settings put system accelerometer_rotation 0 || true

echo "== navigation overlays"
adb shell cmd overlay list | grep -i navbar || true

: > status.txt
for mode in gestural threebutton; do
  echo "== mode: $mode"
  adb shell cmd overlay enable --user 0 "com.android.internal.systemui.navbar.$mode" || true
  adb shell cmd overlay list | grep -i navbar || true
  sleep 5

  set +e
  ./gradlew connectedWithAdsDebugAndroidTest --no-daemon \
    -Pandroid.testInstrumentationRunnerArguments.class=com.majek.dabsh.NavigationInsetsTest
  mode_status=$?
  set -e

  mkdir -p "shots-$mode"
  adb pull /sdcard/Download/dabsh-shots "shots-$mode/" || true
  adb shell rm -rf /sdcard/Download/dabsh-shots || true
  echo "mode $mode exit $mode_status"
  echo "$mode_status" >> status.txt
done

ls -R shots-gestural shots-threebutton | head -60
if grep -qv '^0$' status.txt; then
  echo "one of the navigation modes failed" >&2
  exit 1
fi
