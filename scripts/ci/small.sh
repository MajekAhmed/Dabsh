#!/usr/bin/env bash
# The screens on a small phone with a large system font, and the board in landscape.
#
# The owner's device showed a name cut off inside its field and a line hidden under a card.
# Both only appear when the screen is short and the font is big, so this run sets the emulator
# to 540x960 at 240dpi with font scale 1.5 and photographs those screens.
set -uo pipefail

adb shell settings put global hide_error_dialogs 1 || true
adb shell settings put system accelerometer_rotation 0 || true
adb shell wm size 540x960 || true
adb shell wm density 240 || true
adb shell settings put system font_scale 1.5 || true
adb shell am force-stop com.majek.dabsh || true

mkdir -p shots-small

set +e
./gradlew connectedWithAdsDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.majek.dabsh.SmallScreenShotsTest,com.majek.dabsh.BoardOrientationTest \
  --no-daemon
status=$?
set -e

adb pull /sdcard/Download/dabsh-shots-small shots-small/ || true
adb exec-out screencap -p > shots-small/last-screen.png || true
ls -l shots-small | head -50
exit "$status"
