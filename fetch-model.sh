#!/bin/sh
set -eu
cd "$(dirname "$0")"
manifest=$PWD/speech.sha256
mkdir -p app/src/main/assets/english
cd app/src/main/assets/english
while read -r hash name; do
  if [ ! -e "$name" ] || [ "$(shasum -a 256 "$name" | cut -d' ' -f1)" != "$hash" ]; then
    curl --fail --location --retry 2 "https://download.moonshine.ai/model/small-streaming-en/quantized_26_11_02/$name" -o "$name.part"
    echo "$hash  $name.part" | shasum -a 256 -c -
    mv "$name.part" "$name"
  fi
done < "$manifest"
shasum -a 256 -c "$manifest"
