#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8085/api/v1/tweets"

echo "== idempotent create: same Idempotency-Key twice returns the SAME tweet =="
curl -s -X POST "$BASE" -H 'Content-Type: application/json' -H 'Idempotency-Key: k-123' \
  -H 'X-User-Id: alice' -d '{"text":"hello world"}'; echo
curl -s -X POST "$BASE" -H 'Content-Type: application/json' -H 'Idempotency-Key: k-123' \
  -H 'X-User-Id: alice' -d '{"text":"hello world"}'; echo

echo "== create a few more =="
curl -s -X POST "$BASE" -H 'Content-Type: application/json' -H 'X-User-Id: bob' -d '{"text":"second"}'; echo
curl -s -X POST "$BASE" -H 'Content-Type: application/json' -H 'X-User-Id: bob' -d '{"text":"third"}'; echo

echo "== validation error (blank text) -> 400 =="
curl -s -o /dev/null -w 'status=%{http_code}\n' -X POST "$BASE" \
  -H 'Content-Type: application/json' -d '{"text":""}'

echo "== cursor pagination: first page (limit=2), then follow nextCursor =="
curl -s "$BASE?limit=2"; echo

echo "== not found -> 404 =="
curl -s -o /dev/null -w 'status=%{http_code}\n' "$BASE/tw_9999"
