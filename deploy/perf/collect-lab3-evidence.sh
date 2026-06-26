#!/bin/bash
# ================================
# Lab 3 evidence collector
# ================================
# Usage:
#   LAYER=layer7 BASE_URL=http://<master-ip> bash deploy/perf/collect-lab3-evidence.sh
#   bash deploy/perf/collect-lab3-evidence.sh layer7 http://<master-ip>
# ================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$(dirname "$SCRIPT_DIR")")"
LAYER="${1:-${LAYER:-manual}}"
BASE_URL="${2:-${BASE_URL:-http://localhost:30008}}"
NAMESPACE="${NAMESPACE:-cloudys}"
TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
OUT_DIR="${PROJECT_DIR}/target/lab3-evidence/${TIMESTAMP}-${LAYER}"

mkdir -p "$OUT_DIR"

run_capture() {
  local name="$1"
  shift
  {
    echo "\$ $*"
    "$@"
  } > "${OUT_DIR}/${name}.txt" 2>&1 || true
}

capture_shell() {
  local name="$1"
  shift
  {
    echo "\$ $*"
    bash -lc "$*"
  } > "${OUT_DIR}/${name}.txt" 2>&1 || true
}

copy_if_exists() {
  local source="$1"
  local target_name="$2"
  if [[ -e "$source" ]]; then
    cp -r "$source" "${OUT_DIR}/${target_name}" || true
  fi
}

echo "Collecting Lab 3 evidence"
echo "Layer: $LAYER"
echo "Base URL: $BASE_URL"
echo "Output: $OUT_DIR"

run_capture "git-branch" git branch --show-current
run_capture "git-commit" git log --oneline --decorate -n 5
run_capture "git-status" git status --short --branch

if command -v kubectl >/dev/null 2>&1; then
  run_capture "k8s-nodes" kubectl get nodes -o wide
  run_capture "k8s-pods-wide" kubectl get pods -n "$NAMESPACE" -o wide
  run_capture "k8s-services" kubectl get svc -n "$NAMESPACE" -o wide
  run_capture "k8s-deployments" kubectl get deploy -n "$NAMESPACE" -o wide
  run_capture "k8s-events" kubectl get events -n "$NAMESPACE" --sort-by=.lastTimestamp
  run_capture "k8s-top-pods" kubectl top pods -n "$NAMESPACE"
  run_capture "k8s-top-nodes" kubectl top nodes
  run_capture "k8s-restarts" kubectl get pods -n "$NAMESPACE" -o custom-columns=NAME:.metadata.name,PHASE:.status.phase,RESTARTS:.status.containerStatuses[*].restartCount,NODE:.spec.nodeName
  run_capture "k8s-resource-requests" kubectl get pods -n "$NAMESPACE" -o jsonpath='{range .items[*]}{.metadata.name}{"\n"}{range .spec.containers[*]}{"  "}{.name}{" requests="}{.resources.requests}{" limits="}{.resources.limits}{"\n"}{end}{end}'
  run_capture "redis-info-memory" kubectl exec -n "$NAMESPACE" deploy/redis-cache -- redis-cli INFO memory
  run_capture "redis-info-stats" kubectl exec -n "$NAMESPACE" deploy/redis-cache -- redis-cli INFO stats
  run_capture "redis-info-commandstats" kubectl exec -n "$NAMESPACE" deploy/redis-cache -- redis-cli INFO commandstats
fi

if command -v curl >/dev/null 2>&1; then
  run_capture "gateway-health" curl -fsS "${BASE_URL}/actuator/health"
  run_capture "gateway-prometheus-head" curl -fsS "${BASE_URL}/actuator/prometheus"
fi

copy_if_exists "${PROJECT_DIR}/target/perf-results" "perf-results"

if [[ -r /var/log/nginx/cloudys-lb-access.log ]]; then
  capture_shell "nginx-access-tail" "tail -n 300 /var/log/nginx/cloudys-lb-access.log"
else
  capture_shell "nginx-access-tail" "sudo -n tail -n 300 /var/log/nginx/cloudys-lb-access.log"
fi

if command -v nginx >/dev/null 2>&1; then
  capture_shell "nginx-config-test" "sudo -n nginx -t"
fi

cat > "${OUT_DIR}/README.md" <<EOF
# Lab 3 Evidence

- Layer: ${LAYER}
- Base URL: ${BASE_URL}
- Collected at: ${TIMESTAMP}

Recommended report usage:

- k6 metrics: \`perf-results/summary-*.json\`
- Pod distribution: \`k8s-pods-wide.txt\`
- Resource usage: \`k8s-top-pods.txt\`, \`k8s-top-nodes.txt\`
- Restarts: \`k8s-restarts.txt\`
- Nginx upstream distribution: \`nginx-access-tail.txt\`
- Redis evidence: \`redis-info-stats.txt\`, \`redis-info-commandstats.txt\`, \`redis-info-memory.txt\`
EOF

echo "Evidence saved to: $OUT_DIR"
