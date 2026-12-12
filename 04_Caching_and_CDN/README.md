# 04 · Caching & CDN — runnable demo

- **caching** — cache-aside vs write-through vs write-back write patterns, LRU vs LFU
  eviction, and a hit-ratio metric (DB load = misses).

## Build & run
```
mvn -q -o compile
java -cp caching/target/classes com.codivora.education.hld.caching.CachingDemo
```
