# Reliability & Fault Tolerance — runnable examples

Aggregator for chapter 12. One module demonstrating the per-call "armor" the chapter
builds around the cascade scenario.

## Module
- **resilience** — timeout, retry (exponential backoff + jitter, transient-only,
  idempotent, budgeted), circuit breaker (CLOSED/OPEN/HALF_OPEN), and bulkhead
  isolation — the exact four-part armor that stops one slow dependency from taking
  down a fleet.

## Build & run
```
mvn -q -o compile
cd resilience && java -cp target/classes com.codivora.education.hld.reliability.ResilienceDemo
```
Parent: `spring-boot-starter-parent:3.5.16`, Java 21, groupId `com.codivora.education`.
