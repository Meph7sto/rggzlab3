#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://127.0.0.1}"
PATH_TO_TEST="${PATH_TO_TEST:-/actuator/health}"
INTERVAL_SECONDS="${INTERVAL_SECONDS:-2}"

cat <<MSG
Failover probe started.
In another terminal, stop one backend worker or make one NodePort unavailable.
This probe should keep receiving HTTP 200/401/403/404 style application responses from the remaining backend.
Target: ${BASE_URL}${PATH_TO_TEST}
MSG

while true; do
  timestamp="$(date '+%Y-%m-%d %H:%M:%S')"
  status="$(curl -sS -o /dev/null -w '%{http_code}' "${BASE_URL}${PATH_TO_TEST}" || true)"
  echo "${timestamp} ${status}"
  sleep "${INTERVAL_SECONDS}"
done
