#!/usr/bin/env bash
set -euo pipefail

source "$(dirname "$0")/projects-common.sh"

serial="$(require_single_adb_device)"
apk_rel="app/build/outputs/apk/debug/app-debug.apk"
failed=0

echo "Dispozitiv: $serial"
echo

while IFS= read -r dir; do
  name="$(basename "$(dirname "$dir")")/$(basename "$dir")"
  apk="$dir/$apk_rel"
  echo "=== $name: assembleDebug ==="
  if ! (cd "$dir" && gradle assembleDebug -q); then
    echo "Eșec build: $name" >&2
    failed=1
    continue
  fi
  if [[ ! -f "$apk" ]]; then
    echo "Lipsește APK: $apk" >&2
    failed=1
    continue
  fi
  echo "=== $name: install ==="
  if ! adb -s "$serial" install -r "$apk"; then
    echo "Eșec instalare: $name" >&2
    failed=1
  fi
  echo
done < <(list_gradle_roots)

if ((failed)); then
  exit 1
fi
echo "Build și instalare finalizate pentru toate proiectele."
