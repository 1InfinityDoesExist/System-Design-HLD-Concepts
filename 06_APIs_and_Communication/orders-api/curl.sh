#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8146"

echo "== IDEMPOTENCY: same Idempotency-Key never creates two orders =="
echo "-- first POST (expect 201 Created, new order id) --"
curl -s -i -X POST "$BASE/v1/orders" \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: key-abc' \
  -d '{"item":"widget","quantity":2,"unitPrice":9.99}' | sed -n '1p;/^Idempotent-Replay/p;$p'
echo
echo "-- retry SAME key (expect 200, Idempotent-Replay: true, SAME id) --"
curl -s -i -X POST "$BASE/v1/orders" \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: key-abc' \
  -d '{"item":"widget","quantity":2,"unitPrice":9.99}' | sed -n '1p;/^Idempotent-Replay/p;$p'
echo
echo "-- POST with no Idempotency-Key (expect 400) --"
curl -s -o /dev/null -w '%{http_code}\n' -X POST "$BASE/v1/orders" \
  -H 'Content-Type: application/json' \
  -d '{"item":"widget","quantity":2,"unitPrice":9.99}'
echo

echo "== seed a few more orders (distinct keys) =="
for i in 1 2 3 4 5; do
  curl -s -o /dev/null -X POST "$BASE/v1/orders" \
    -H 'Content-Type: application/json' \
    -H "Idempotency-Key: seed-$i" \
    -d "{\"item\":\"item-$i\",\"quantity\":$i,\"unitPrice\":5.00}"
done

echo "== CURSOR PAGINATION: walk pages of size 2 (stable, O(page)) =="
echo "-- page 1 --"
curl -s "$BASE/v1/orders?limit=2"
echo
echo "-- page 2 (cursor from nextCursor above) --"
curl -s "$BASE/v1/orders?limit=2&cursor=2"
echo
echo "-- page 3 --"
curl -s "$BASE/v1/orders?limit=2&cursor=4"
echo

echo "== VERSIONING: v1 vs v2 shape for the SAME data =="
echo "-- /v1/orders (item, no money fields) --"
curl -s "$BASE/v1/orders?limit=1"
echo
echo "-- /v2/orders (item renamed -> sku, adds amount + currency) --"
curl -s "$BASE/v2/orders?limit=1"
echo
