#!/usr/bin/env bash
# Retry Maven on transient Central rate-limits / transfer errors.
set -euo pipefail

max_attempts="${MVN_RETRY_ATTEMPTS:-4}"
attempt=1

while true; do
  if mvn "$@"; then
    exit 0
  fi
  status=$?
  if (( attempt >= max_attempts )); then
    echo "mvn-with-retry: failed after ${max_attempts} attempts (exit ${status})" >&2
    exit "${status}"
  fi
  sleep_for=$(( attempt * 30 ))
  echo "mvn-with-retry: attempt ${attempt} failed (exit ${status}); sleeping ${sleep_for}s..." >&2
  sleep "${sleep_for}"
  attempt=$(( attempt + 1 ))
done
