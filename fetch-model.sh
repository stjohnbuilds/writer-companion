#!/bin/sh
set -eu
cd "$(dirname "$0")"
manifest=$PWD/speech.sha256
sha256() { if command -v shasum > /dev/null 2>&1; then shasum -a 256 "$@"; else sha256sum "$@"; fi; }
mkdir -p app/src/main/assets/english
cd app/src/main/assets/english
while read -r hash name; do
  if [ ! -e "$name" ] || [ "$(sha256 "$name" | cut -d' ' -f1)" != "$hash" ]; then
    curl --fail --location --retry 2 "https://download.moonshine.ai/model/small-streaming-en/quantized_26_11_02/$name" -o "$name.part"
    echo "$hash  $name.part" | sha256 -c -
    mv "$name.part" "$name"
  fi
done < "$manifest"
sha256 -c "$manifest"
