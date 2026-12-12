# Estimation and API Design — Spring Boot Examples

The two skills an HLD interview tests up front: sizing a system with back-of-the-envelope math, and
designing a clean REST API.

## Modules

- `estimator` — a plain-Java capacity **estimator**: from a workload's assumptions (writes/reads per
  day, record size, retention, peak factor) it derives QPS (avg + peak), storage/day and /year,
  bandwidth, and cache memory, and prints the read:write ratio insight. Run its `main()`.
- `api-design` — a Spring Boot REST API (tweet feed) demonstrating versioning, status codes,
  **cursor pagination**, **idempotency keys**, Bean Validation, and `@RestControllerAdvice` errors.
  Run with `spring-boot:run` + `curl.sh`.

## Build

```
mvn -q -o compile
```

Run the estimator:

```
cd estimator && java -cp target/classes com.codivora.education.hld.estimation.EstimationDemo
```

Run the API (then `./curl.sh` in another shell):

```
cd api-design && mvn -q -o spring-boot:run
```
