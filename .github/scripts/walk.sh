#!/bin/bash
# Runs the screen walk on the emulator and copies the screenshots out, pass or fail.
set -uo pipefail
mkdir -p screens
# Rule is: a slow system app must never put a "not responding" box over the walk.
adb shell settings put global hide_error_dialogs 1 || true
adb logcat -c || true
./gradlew --no-daemon connectedDebugAndroidTest -Pabi=x86_64
status=$?
adb pull /data/local/tmp/screens/. screens/ || true
if [ "$status" -ne 0 ]; then adb logcat -d -t 4000 > screens/logcat-after-failure.txt || true; fi
ls screens | wc -l
exit $status
