#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
NGINX_DIR="$(cd "${SCRIPT_DIR}/../nginx" && pwd)"

BASE_URL="${BASE_URL:-http://127.0.0.1}"
REQUESTS="${REQUESTS:-60}"
PATH_TO_TEST="${PATH_TO_TEST:-/actuator/health}"
ACCESS_LOG="${ACCESS_LOG:-/var/log/nginx/cloudys-lb-access.log}"
NGINX_TARGET="${NGINX_TARGET:-/etc/nginx/conf.d/cloudys.conf}"

if [ "$#" -gt 0 ]; then
  configs=("$@")
else
  configs=(
    cloudys-round-robin.conf
    cloudys-weighted.conf
    cloudys-ip-hash.conf
    cloudys-least-conn.conf
    cloudys-consistent-hash.conf
    cloudys-random-two-least-conn.conf
  )
fi

sudo cp "${NGINX_DIR}/proxy_params" /etc/nginx/proxy_params

for config in "${configs[@]}"; do
  echo
  echo "=== Testing ${config} ==="
  sudo cp "${NGINX_DIR}/${config}" "${NGINX_TARGET}"
  sudo nginx -t
  sudo systemctl reload nginx
  sudo sh -c ": > ${ACCESS_LOG}" || true
  sleep 1

  BASE_URL="${BASE_URL}" \
    REQUESTS="${REQUESTS}" \
    PATH_TO_TEST="${PATH_TO_TEST}" \
    ACCESS_LOG="${ACCESS_LOG}" \
    bash "${SCRIPT_DIR}/test-nginx-lb.sh"
done
