#!/bin/bash
# Publish only the exact APK checked on the emulator from a clean pushed commit.
set -euo pipefail
cd "$(dirname "$0")"
repo=stjohnbuilds/writer-companion
apk=app/build/outputs/apk/release/app-release.apk
tools="${ANDROID_HOME:?}/build-tools/36.0.0"
expected="${1:?Supply the SHA256 of the tested package}"
notes="${2:?Supply short release notes}"
test -z "$(git status --porcelain)"
test "$(gh api repos/$repo --jq .visibility)" = public
rev=$(git rev-parse HEAD)
test "$rev" = "$(gh api repos/$repo/commits/main --jq .sha)"
test "$expected" = "$(shasum -a 256 "$apk" | cut -d' ' -f1)"
"$tools/apksigner" verify --print-certs "$apk" | grep -Fx 'Signer #1 certificate SHA-256 digest: 8c3d2ae241eb1227f329fdbdf093b6ec22856c834c8800db38888abbb22820c6'
python3 check-package.py "$apk"
version=$("$tools/aapt" dump badging "$apk" | sed -n "s/^package: name='com.stjohnbuilds.writercompanion' .*versionName='\([^']*\)'.*/\1/p")
test -n "$version"
tag=v$version
name=Writer-Companion.apk
size=$(wc -c < "$apk" | tr -d ' ')
temp=$(mktemp -d)
trap 'unlink "$temp/$name" 2>/dev/null || true; rmdir "$temp"' EXIT
ln -s "$PWD/$apk" "$temp/$name"
gh release create "$tag" --repo "$repo" --draft --target "$rev" --title "Writer Companion $version" \
  --notes "On Android, open **$name** under Assets and tap **Update**. Keep the current app installed.

$notes" "$temp/$name"
verify_asset() {
    test "$(gh release view "$1" --repo "$repo" --json assets --jq '.assets[] | [.name,.size,.digest] | join(" ")')" = "$name $size sha256:$expected"
}
verify_asset "$tag"
gh release edit "$tag" --repo "$repo" --draft=false --latest
test "$(gh api repos/$repo/releases/latest --jq .tag_name)" = "$tag"
verify_asset "$tag"
gh release view "$tag" --repo "$repo" --json url --jq .url
