#!/usr/bin/env bash
# Shared helpers for concept batch scripts.

concepts_root() {
  cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd
}

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"

list_concept_dirs() {
  local root
  root="$(concepts_root)"
  find "$root" -maxdepth 1 -mindepth 1 -type d -name '[0-9][0-9]-*' | sort
}

require_single_adb_device() {
  local -a devices=()
  while IFS= read -r line; do
    devices+=("$line")
  done < <(adb devices | awk 'NR > 1 && $2 == "device" { print $1 }')

  if ((${#devices[@]} != 1)); then
    echo "Este necesar exact un dispozitiv cu starea device (găsite: ${#devices[@]})." >&2
    adb devices >&2
    exit 1
  fi
  printf '%s' "${devices[0]}"
}