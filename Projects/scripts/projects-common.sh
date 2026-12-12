#!/usr/bin/env bash
# Shared helpers for project batch scripts.

projects_root() {
  cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd
}

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"

# Wrapper directories under Projects/ (01_hello_world, …).
list_project_wrappers() {
  local root
  root="$(projects_root)"
  find "$root" -maxdepth 1 -mindepth 1 -type d -name '[0-9][0-9]_*' | sort
}

# Gradle module root for a wrapper (directory that contains settings.gradle).
gradle_root_for_wrapper() {
  local wrapper="$1"
  local settings
  settings="$(find "$wrapper" -maxdepth 2 -type f -name settings.gradle | sort | head -n 1)"
  if [[ -z "$settings" ]]; then
    return 1
  fi
  dirname "$settings"
}

# Prints one absolute Gradle root per line, in wrapper order.
list_gradle_roots() {
  local wrapper gradle_dir
  while IFS= read -r wrapper; do
    if gradle_dir="$(gradle_root_for_wrapper "$wrapper")"; then
      printf '%s\n' "$gradle_dir"
    else
      echo "Lipsește settings.gradle sub $(basename "$wrapper")." >&2
      return 1
    fi
  done < <(list_project_wrappers)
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
