#!/bin/bash
# Rebuild the native dependency against the newer runtime. The original C API
# bindings have versioned ELF imports, so swapping one .so alone is unsafe.
set -euo pipefail
cd "$(dirname "$0")"
out="$PWD/app/libs"
mkdir -p "$out"
work="${SPEECH_BUILD_DIR:-$PWD/.native-build}"
ndk="${ANDROID_HOME:?Set ANDROID_HOME}/ndk/28.2.13676358"
case "$(uname -s)" in
    Darwin) host=darwin-x86_64 ;;
    Linux) host=linux-x86_64 ;;
    *) echo "Unsupported build host"; exit 1 ;;
esac
tools="$ndk/toolchains/llvm/prebuilt/$host/bin"
sha256() { if command -v shasum > /dev/null 2>&1; then shasum -a 256 "$@"; else sha256sum "$@"; fi; }
test -x "$tools/llvm-strip"
mkdir -p "$work"
cd "$work"
rev=d8d8fa29d05ca67441a7719e70099f9f48917a93
base=https://repo.maven.apache.org/maven2
get() {
    if ! test -f "$2"; then
        curl -fsSL --retry 2 "$1" -o "$2.part"
        echo "$3  $2.part" | sha256 -c -
        mv "$2.part" "$2"
    fi
    echo "$3  $2" | sha256 -c -
}
get "$base/ai/moonshine/moonshine-voice/0.1.6/moonshine-voice-0.1.6.aar" upstream.aar 65282ac1a1381ee99ecf1190f9059c9ef41684e8afb3fea90db8ca150865b52d
get "$base/com/microsoft/onnxruntime/onnxruntime-android/1.25.1/onnxruntime-android-1.25.1.aar" ort.aar 08ccb60c93bd027843e8227743ddcb0275a00ee706cb0df4bae91cc1a21a55f5
if ! test -d moon-src; then
    git clone --depth 1 --branch v0.1.6 --filter=blob:none --no-checkout https://github.com/moonshine-ai/moonshine.git moon-src
    (
        cd moon-src
        git config --local filter.lfs.process ''
        git config --local filter.lfs.required false
        git config --local filter.lfs.smudge cat
        git config --local filter.lfs.clean cat
        git sparse-checkout set --no-cone '/core/' '!/core/third-party/onnxruntime/lib/' '/language-bindings/android/moonshine-jni/'
        git checkout -q HEAD
    )
fi
test "$(git -C moon-src rev-parse HEAD)" = "$rev"
for f in core/moonshine-tts/src/zipvoice-voices-data.cpp core/cpp-annote/src/community1_cpp_annote_embedded.cpp; do
    hash=$(git -C moon-src show "HEAD:$f" | sed -n 's/oid sha256://p')
    if grep -q '^version https://git-lfs.github.com/spec' "moon-src/$f"; then
        get "https://media.githubusercontent.com/media/moonshine-ai/moonshine/$rev/$f" "moon-src/$f.full" "$hash"
        mv "moon-src/$f.full" "moon-src/$f"
    fi
    echo "$hash  moon-src/$f" | sha256 -c -
done
ort=moon-src/core/third-party/onnxruntime/lib/android/arm64
mkdir -p "$ort"
unzip -p ort.aar jni/arm64-v8a/libonnxruntime.so > "$ort/libonnxruntime.so"
map="-ffile-prefix-map=$PWD=source -ffile-prefix-map=$HOME=build"
cmake -S moon-src/core -B native-clean -DCMAKE_C_FLAGS="$map" -DCMAKE_CXX_FLAGS="$map" -DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-26 -DCMAKE_BUILD_TYPE=Release -DCMAKE_POLICY_VERSION_MINIMUM=3.5
cmake --build native-clean --target moonshine-jni -j5
jni=package/jni/arm64-v8a
mkdir -p "$jni"
unzip -oq upstream.aar -x 'jni/*' -d package
cp "$ort/libonnxruntime.so" native-clean/libmoonshine.so native-clean/moonshine-jni/libmoonshine-jni.so "$jni/"
"$tools/llvm-strip" --strip-unneeded "$jni/libmoonshine.so" "$jni/libmoonshine-jni.so"
"$tools/llvm-readelf" --version-info "$jni/libmoonshine.so" | grep 'Name: VERS_1.25.1'
(cd package; zip -q -r "$out/speech.new.aar" .)
mv "$out/speech.new.aar" "$out/speech.aar"
