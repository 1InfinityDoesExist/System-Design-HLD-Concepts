# observability — metrics, structured logs, trace propagation

Plain-Java demo of the three pillars from chapter 10, joined by one trace id.

## What it demonstrates
1. **Metric shapes** — `Counter` (monotonic), `Gauge` (up/down, a saturation signal),
   `Histogram` (bucketed distribution).
2. **Percentiles vs average** — the mean looks healthy while p99 exposes the tail.
3. **Histogram internals** — cumulative `le` buckets + `_count`/`_sum`; a p99 is found
   by walking buckets to `0.99 x count` and linearly interpolating, so it is an
   *estimate* (error grows with bucket width).
4. **Merge across hosts** — averaging two hosts' p99s is wrong; summing bucket
   counters then taking the quantile is right.
5. **Reset-aware `rate()`** — a pod restart makes naive `last-first` go negative;
   `rate()` adds the pre-reset value back; error ratio = `rate(errors)/rate(requests)`.
6. **Trace propagation** — W3C `traceparent` (`00-traceid-parentid-flags`): the trace-id
   is constant, the parent-id is rewritten per hop into the child's `parentSpanId`;
   spans stitch into a waterfall, the slow hop is localized, and structured JSON logs
   filtered by that trace id explain why. Dropping the header splits the trace.
7. **Tail compounding** — `1 - 0.99^10 ~ 9.6%` chance one of ten fan-out calls is slow.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.observability.ObservabilityDemo
```
