# Observability — runnable examples

Aggregator for chapter 10. One focused module: the chapter's thesis is "one trace id,
three shapes," so a single demo shows metrics + structured logs + trace propagation
stitched together by a single id.

## Module
- **observability** — counter/gauge/histogram, p50/p95/p99 from cumulative buckets
  (and why a bucket p99 is an estimate), merging histograms across hosts,
  reset-aware `rate()`, structured JSON logging, and W3C `traceparent` propagation
  across three services into a waterfall.

## Build & run
```
mvn -q -o compile
cd observability && java -cp target/classes com.codivora.education.hld.observability.ObservabilityDemo
```
Parent: `spring-boot-starter-parent:3.5.16`, Java 21, groupId `com.codivora.education`.
