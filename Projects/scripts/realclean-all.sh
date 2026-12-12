#!/usr/bin/env bash
set -euo pipefail

source "$(dirname "$0")/projects-common.sh"

bash "$(dirname "$0")/clean-all.sh"

failed=0
while IFS= read -r dir; do
  name="$(basename "$(dirname "$dir")")/$(basename "$dir")"
  gradle_cache="$dir/.gradle"
  if [[ -d "$gradle_cache" ]]; then
    echo "=== realclean: $name (.gradle) ==="
    if rm -rf "$gradle_cache"; then
      :
    else
      echo "Eșec la ștergerea $gradle_cache" >&2
      failed=1
    fi
  fi
done < <(list_gradle_roots)

if ((failed)); then
  exit 1
fi
echo "Realclean finalizat pentru toate proiectele."
