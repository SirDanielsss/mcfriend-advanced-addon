#!/usr/bin/env bash
# Retry a Gradle invocation when Maven Central answers HTTP 429.
set -euo pipefail

if [[ $# -lt 1 ]]; then
  echo "usage: gradle-retry.sh <gradlew> [gradle args...]" >&2
  exit 2
fi

gradlew="$1"
shift
attempt=1
max=6
delay=30
log="$(mktemp)"

while true; do
  set +e
  bash "$gradlew" "$@" 2>&1 | tee "$log"
  status=${PIPESTATUS[0]}
  set -e
  if [[ "$status" -eq 0 ]]; then
    exit 0
  fi
  if [[ "$attempt" -ge "$max" ]] || ! grep -Eq 'status code 429|Too Many Requests' "$log"; then
    exit "$status"
  fi
  echo "Gradle got HTTP 429, retry ${attempt}/${max} after ${delay}s" >&2
  sleep "$delay"
  attempt=$((attempt + 1))
  delay=$((delay * 2))
done
