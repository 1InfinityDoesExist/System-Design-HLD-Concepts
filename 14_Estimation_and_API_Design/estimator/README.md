# Estimator — back-of-envelope capacity math

A runnable demo of the interview skill from the chapter: turn **one input (daily volume)**
into the four numbers that size any system — QPS, storage, bandwidth, cache — plus a server
count and a latency-ladder p99 check. Plain Java, Streams style, `main()` prints the trace.

## What the code does

- **`Workload`** — a record of the inputs (writes/day, reads/day, record size, payload size,
  retention, peak factor, media attach rate/size, hot-set fraction) built through a small fluent
  `Builder`. `perUser(w, r)` derives daily volume from `dau`; validation is fail-fast in the
  compact constructor (positive volumes, `peakFactor >= 1`, `hotSetFraction` in `(0, 1]`).
- **`Estimator`** — the pure cascade, one multiplication per link, in the fixed order the chapter
  teaches:
  1. **QPS** = daily volume ÷ `10^5 s/day`, computed for **reads and writes separately**, then
     `× peakFactor` for the busy hour. The **read:write ratio** is the architecture-deciding number.
  2. **Storage** = writes/day × record size, then `× 365` (per year) and `× retentionYears`. A
     separate **media/day** line applies the attach-rate × media-size — the "does media dominate?"
     check that breaks every text-only estimate.
  3. **Bandwidth** = peak read QPS × payload size (egress, the real bill for read-heavy media).
  4. **Cache** = last day's stored bytes × `hotSetFraction` (the 80/20 hot-set heuristic).
  5. **Servers** = peak read QPS ÷ per-node capacity, rounded up, `× 1.5` headroom.
- **`CapacityEstimate`** — the record of computed numbers; `mediaDominatesText()` drives the
  media conclusion.
- **`ServerTier`** — an enum of realistic per-node throughputs (app ~5K, Postgres ~10K,
  Redis ~100K ops/s) with `nodesFor(peakQps)`.
- **`LatencyLadder`** — Dean's numbers as an enum (ns per hop). `totalNanos(path)` sums a critical
  path with a stream and `withinBudget(path, slo)` checks it — the ladder used as a p99 calculator.
- **`Sizes`** — formatting helpers (`bytes`, `count`, `qps`, `millis`) that scale to KB/MB/GB/TB and
  K/M/B using powers of ten, so output reads in magnitudes, not raw digits.

## What the demo shows (three workloads + the ladder)

- **generic social app** (10M DAU, 2 writes + 18 reads/user) — the section-7 cascade: 2K/6K QPS,
  7.3 TB/yr, 4 GB cache, ~9:1 read-heavy.
- **url shortener** (100M new URLs/month, 100:1) — a read-heavy end-to-end estimate: ~6.7K peak
  read QPS, 3 TB over 5 years, cache-first conclusion.
- **twitter-like** — the **media check**: 120 GB/day of text but **8 TB/day of media**, so media
  dwarfs text → object store + CDN; 50:1 ratio → fan-out-on-write; 600K peak read QPS → ~180 nodes.
- **latency ladder** — a same-DC path sums to ~11 ms (fits a 200 ms p99), but adding **one**
  cross-continent hop jumps to ~161 ms, eating ~93% of the path → geo-replicate.

Each number ends in a **conclusion** (cache? shard? replicate? object store?), which is the whole
point of estimating in an interview.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.estimation.EstimationDemo
```
