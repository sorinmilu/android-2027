#!/usr/bin/env bash
set -euo pipefail

source "$(dirname "$0")/concepts-common.sh"

failed=0
while IFS= read -r dir; do
  name="$(basename "$dir")"
  echo "=== clean: $name ==="
  if (cd "$dir" && gradle clean -q); then
    :
  else
    echo "Eșec: $name" >&2
    failed=1
  fi
done < <(list_concept_dirs)

if ((failed)); then
  exit 1
fi
echo "Curățare finalizată pentru toate conceptele."