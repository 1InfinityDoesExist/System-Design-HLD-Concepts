# caching

The three write patterns and LRU vs LFU eviction, with a hit-ratio metric showing
DB load = misses.

## Mechanism
- `Cache` — fixed capacity over a pluggable `EvictionPolicy`; tracks hits/misses.
  - `LruPolicy` — access-ordered `LinkedHashMap`; evicts the least-recently-used.
  - `LfuPolicy` — frequency map; evicts the least-frequently-used (ties by insertion).
- `CacheStore` write patterns over a counted `Database`:
  - `CacheAside` — read: get -> miss -> DB -> set; write: DB then DELETE key.
  - `WriteThrough` — write: cache + DB synchronously (read-after-write is fresh).
  - `WriteBack` — write: cache + mark dirty, ACK now; `flush()` writes DB later;
    `crash()` before flush loses the write.

## Edge cases shown
- Same access script: LRU evicts the hot-but-old A; LFU keeps A and evicts cold C.
- Cache-aside read-after-write is a MISS (repopulate); write-through is a HIT (fresh);
  write-back is fast but the DB stays stale until flush, and a crash loses the write.
- Skewed 10k reads with a 100-entry cache: high hit ratio, DB reads = misses, plus the
  blended-latency formula.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.caching.CachingDemo
```
