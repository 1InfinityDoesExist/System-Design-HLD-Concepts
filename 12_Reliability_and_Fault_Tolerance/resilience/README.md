# resilience — the per-call armor against the cascade

Plain-Java demo of chapter 12's resilience toolkit, built on the cascade scenario
(one slow dependency exhausting a shared pool).

## What it demonstrates
1. **Timeout** — the client default is infinity; a bounded timeout turns an unbounded
   hang into a fast, handleable failure (slow is worse than dead).
2. **Retry** — transient-only (retry 503/429, never 4xx); exponential backoff with a
   cap; **jitter** collapses a 10,000-client synchronized retry wave from a 10k peak to
   ~1k; idempotency keys make a retried charge safe (one execution, not two); a retry
   budget caps outage-time amplification from 2.0x to 1.1x.
3. **Circuit breaker** — a real CLOSED -> OPEN -> HALF_OPEN state machine driven over a
   virtual clock: it trips after the failure threshold, fast-fails while OPEN to give
   the dependency air, and a single HALF_OPEN probe decides recovery.
4. **Bulkhead** — a shared pool lets recommendations starve checkout (0/30 served);
   per-dependency pools contain the blast radius (checkout 30/30 served).

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.reliability.ResilienceDemo
```
The circuit breaker uses an injected clock so the state machine is exercised
deterministically without real sleeps.
