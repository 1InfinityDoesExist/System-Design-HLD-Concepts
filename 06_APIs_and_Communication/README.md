# 06 · APIs & Communication — runnable REST demo

- **orders-api** — a Spring Boot REST service showing cursor pagination, idempotency
  keys on POST, and v1-vs-v2 versioning. Exercise it with `curl.sh`.

## Build & run
```
mvn -q -o compile
mvn -q -o spring-boot:run -pl orders-api   # starts on :8146
./orders-api/curl.sh
```
