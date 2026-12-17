#!/bin/bash
# Runs the screen walk on the emulator and copies the screenshots out, pass or fail.
set -uo pipefail
mkdir -p screens
# Rule is: a slow system app must never put a "not responding" box over the walk.
adb shell settings put global hide_error_dialogs 1 || true
adb logcat -c || true
log=$(mktemp)
./gradlew --no-daemon connectedDebugAndroidTest -Pabi=x86_64 2>&1 | tee "$log"
status=${PIPESTATUS[0]}
# Rule is: when the public library site refuses with "too many requests" (status 429), wait and try
# once more, because that refusal is the site's limit and says nothing about the app.
if [ "$status" -ne 0 ] && grep -q "status code 429" "$log"; then
  echo "The library site said too many requests. Waiting two minutes, then trying once more."
  sleep 120
  ./gradlew --no-daemon connectedDebugAndroidTest -Pabi=x86_64
  status=$?
fi
rm -f "$log"
adb pull /data/local/tmp/screens/. screens/ || true
if [ "$status" -ne 0 ]; then adb logcat -d -t 4000 > screens/logcat-after-failure.txt || true; fi
ls screens | wc -l
exit $status
