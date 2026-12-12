#!/usr/bin/env bash
# Runs the on-device walkthrough and keeps the pictures.
#
# This lives in a file, not inline in the workflow: the emulator action runs each line of an
# inline script as its own `sh -c`, so a loop or a multi-line block there never parses.
set -uo pipefail

adb shell settings put global hide_error_dialogs 1 || true
adb shell settings put system accelerometer_rotation 0 || true

mkdir -p shots

set +e
./gradlew connectedWithAdsDebugAndroidTest --no-daemon
status=$?
set -e

adb pull /sdcard/Download/dabsh-shots shots/ || true
adb exec-out screencap -p > shots/last-screen.png || true
ls -l shots | head -50
exit "$status"
