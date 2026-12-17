#!/bin/bash
# Runs the screen walk on the emulator and copies the screenshots out, pass or fail.
set -uo pipefail
mkdir -p screens
./gradlew --no-daemon connectedDebugAndroidTest -Pabi=x86_64
status=$?
adb pull /data/local/tmp/screens/. screens/ || true
ls screens | wc -l
exit $status
