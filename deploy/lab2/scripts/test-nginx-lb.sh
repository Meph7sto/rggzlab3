#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://127.0.0.1}"
REQUESTS="${REQUESTS:-30}"
PATH_TO_TEST="${PATH_TO_TEST:-/actuator/health}"
ACCESS_LOG="${ACCESS_LOG:-/var/log/nginx/cloudys-lb-access.log}"

echo "Target: ${BASE_URL}${PATH_TO_TEST}"
echo "Requests: ${REQUESTS}"

for i in $(seq 1 "${REQUESTS}"); do
  status="$(curl -sS -o /dev/null -w '%{http_code}' "${BASE_URL}${PATH_TO_TEST}")"
  printf '%03d %s\n' "${i}" "${status}"
done

echo
echo "Upstream distribution from ${ACCESS_LOG}:"
if [ -r "${ACCESS_LOG}" ]; then
  grep 'upstream=' "${ACCESS_LOG}" \
    | awk -F'upstream=' '{print $2}' \
    | awk '{print $1}' \
    | sort \
    | uniq -c \
    | sort -nr
else
  echo "Cannot read ${ACCESS_LOG}. Run with sudo or set ACCESS_LOG to a readable file."
fi
