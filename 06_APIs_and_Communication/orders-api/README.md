# orders-api

A Spring Boot REST service demonstrating the three API disciplines the chapter says
page you at night: **cursor pagination**, **idempotency keys**, and **versioning**.

## Endpoints
- `POST /v1/orders` (header `Idempotency-Key` required) — first call creates (201); a
  retry with the same key returns the stored order (200, `Idempotent-Replay: true`), so
  a timeout + retry can never double-create.
- `GET /v1/orders?cursor=&limit=` — keyset/cursor pagination: `WHERE id > cursor LIMIT n`,
  O(page) and stable under concurrent inserts; returns `{items, nextCursor}`.
- `GET /v2/orders?cursor=&limit=` — versioned shape: `item` renamed to `sku` (breaking,
  hence v2) plus additive `amount` + `currency`.

## Mechanism
- `OrderService` — `ConcurrentSkipListMap` keeps orders ordered by id for cursor seeks;
  `computeIfAbsent` on the idempotency-key map is the atomic unique-insert.
- Bean Validation on `CreateOrderRequest`; `@RestControllerAdvice` maps bad input to 400.

## Run
```
mvn -q -o spring-boot:run     # starts on :8146
./curl.sh                     # in another shell
```
