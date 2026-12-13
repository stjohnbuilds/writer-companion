#!/bin/bash
# Run against the last delivered APK before replacing it. Never installs or publishes.
set -euo pipefail
cd "$(dirname "$0")"
old="${1:?Supply the current installed release APK path}"
new=app/build/outputs/apk/release/app-release.apk
tools="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/36.0.0"
id=com.stjohnbuilds.writercompanion
key=8c3d2ae241eb1227f329fdbdf093b6ec22856c834c8800db38888abbb22820c6
./gradlew testDebugUnitTest lintRelease assembleRelease
version() {
    "$tools/aapt" dump badging "$1" | sed -n "s/^package: name='$id' versionCode='\([0-9]*\)'.*/\1/p"
}
for file in "$old" "$new"; do
    "$tools/apksigner" verify --print-certs "$file" | grep -Fx "Signer #1 certificate SHA-256 digest: $key"
done
test "$(version "$new")" -gt "$(version "$old")"
"$tools/zipalign" -c -P 16 4 "$new"
permissions=$("$tools/aapt" dump permissions "$new" | sed -n "s/^uses-permission: name='\([^']*\)'.*/\1/p" | sort)
test "$permissions" = "$(printf '%s\n' android.permission.INTERNET android.permission.RECORD_AUDIO android.permission.REQUEST_INSTALL_PACKAGES "$id.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION")"
python3 check-package.py "$new"
files=$(unzip -Z1 "$new")
if grep -Eq 'check\.pcm|testbench' <<< "$files"; then exit 1; fi
test "$(grep -c 'libonnxruntime.so' <<< "$files")" = 1
for lib in libmoonshine libonnxruntime; do
    unzip -p "$new" "lib/arm64-v8a/$lib.so" | strings | grep -Fx 'VERS_1.25.1'
done
du -h "$old" "$new"
echo "Still required: install over previous version, check saved draft, recording, interruption and retry."
