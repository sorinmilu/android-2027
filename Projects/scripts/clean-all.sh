#!/usr/bin/env bash
set -euo pipefail

source "$(dirname "$0")/projects-common.sh"

failed=0
while IFS= read -r dir; do
  name="$(basename "$(dirname "$dir")")/$(basename "$dir")"
  echo "=== clean: $name ==="
  if (cd "$dir" && gradle clean -q); then
    :
  else
    echo "Eșec: $name" >&2
    failed=1
  fi
done < <(list_gradle_roots)

if ((failed)); then
  exit 1
fi
echo "Curățare finalizată pentru toate proiectele."
