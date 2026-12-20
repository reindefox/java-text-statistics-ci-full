#!/usr/bin/env bash
set -euo pipefail

: "${IMAGE_REF:?IMAGE_REF must reference the image built by this workflow}"
BASE_URL="${E2E_BASE_URL:-http://127.0.0.1:18080}"
CONTAINER_NAME="text-statistics-e2e-${GITHUB_RUN_ID:-local}"
RESULTS_DIR="${GITHUB_WORKSPACE:-$PWD}/test-results"
RESPONSE_FILE="$RESULTS_DIR/e2e-response.json"
mkdir -p "$RESULTS_DIR"

cleanup() {
  docker rm -f "$CONTAINER_NAME" >/dev/null 2>&1 || true
}
trap cleanup EXIT

# The no-argument entry point starts the HTTP API inside the actual image.
docker run -d --name "$CONTAINER_NAME" -p 127.0.0.1:18080:8080 "$IMAGE_REF" >/dev/null

ready=false
for attempt in $(seq 1 30); do
  if curl --fail --silent "$BASE_URL/health" >/dev/null; then
    ready=true
    break
  fi
  sleep 2
done
if [ "$ready" != true ]; then
  echo "HTTP service did not become ready" >&2
  docker logs "$CONTAINER_NAME" >&2 || true
  exit 1
fi

curl --fail --silent --show-error \
  -H 'Content-Type: text/plain; charset=utf-8' \
  --data-binary 'Hello, world! Hello Java.' \
  "$BASE_URL/api/analyze" > "$RESPONSE_FILE"

python3 - "$RESPONSE_FILE" <<'PY'
import json
import pathlib
import sys

actual = json.loads(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8"))
expected = {"characters": 25, "words": 4, "uniqueWords": 3}
if actual != expected:
    raise SystemExit(f"E2E assertion failed: expected {expected}, got {actual}")
print(f"E2E passed: {actual}")
PY
