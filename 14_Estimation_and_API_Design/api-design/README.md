# API Design — REST done right

A small Spring Boot REST API (a Twitter-style tweet feed) that demonstrates the API-design rules an
HLD interview expects: versioning, correct status codes, pagination, idempotency, and clean errors.

## What the code does

- **`Tweet`** (domain) — an immutable record with a monotonic `seq` used for ordering/pagination.
- **`CreateTweetRequest`** / **`TweetResponse`** / **`FeedPage`** / **`ErrorResponse`** (dto) — the
  request/response contracts; Bean Validation (`@NotBlank`, `@Size(max=280)`) guards input.
- **`TweetService`** — thread-safe in-memory store: a `ConcurrentSkipListMap` keyed by `seq` (for
  ordered feeds), an id index, and an **idempotency-key map** so a retried `POST` with the same
  `Idempotency-Key` returns the original tweet instead of creating a duplicate.
- **`TweetController`** — the REST surface under `/api/v1/tweets`:
  - `POST` create → `201 Created` + `Location`, honoring the `Idempotency-Key` header.
  - `GET /{id}` → `200` or `404`.
  - `GET ?limit=&cursor=` → **cursor pagination**; the response carries `nextCursor` to fetch the
    next page (stable under inserts, unlike offset paging).
- **`GlobalExceptionHandler`** (`@RestControllerAdvice`) — turns validation failures into `400` and
  missing resources into `404`, each with a clean `ErrorResponse` body.

Written in the Streams style (`stream().map`, `sorted`, `toList`) with no comments.

## Run

```
mvn -q -o spring-boot:run
# in another shell:
./curl.sh
```

## What `curl.sh` shows

Idempotent create (same key twice → same id), a validation `400`, cursor pagination, and a `404`.
