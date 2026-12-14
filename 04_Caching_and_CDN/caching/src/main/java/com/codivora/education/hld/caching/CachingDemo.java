package com.codivora.education.hld.caching;

import java.util.Random;
import java.util.stream.IntStream;

public final class CachingDemo {

  private CachingDemo() {}

  public static void main(String[] args) {
    eviction();
    writePatterns();
    hitRatio();
  }

  private static void eviction() {
    System.out.println("=== EVICTION: LRU vs LFU (capacity 3) ===");
    System.out.println("script: put A, read A x3, put B, put C, read B, put D");
    evictionScenario(new Cache(3, new LruPolicy()));
    evictionScenario(new Cache(3, new LfuPolicy()));
    System.out.println(
        "LRU drops A (hot but least-recent); LFU keeps A, drops C (least-frequent).");
    System.out.println();
  }

  private static void evictionScenario(Cache cache) {
    cache.put("A", "a");
    cache.get("A");
    cache.get("A");
    cache.get("A");
    cache.put("B", "b");
    cache.put("C", "c");
    cache.get("B");
    String evicted = cache.put("D", "d").orElse("(none)");
    System.out.println(
        "  "
            + cache.policyName()
            + ": inserted D -> evicted "
            + evicted
            + ", final keys "
            + cache.keys());
  }

  private static void writePatterns() {
    System.out.println("=== WRITE PATTERNS: read-after-write behaviour + DB load ===");
    cacheAsidePattern();
    writeThroughPattern();
    writeBackPattern();
    System.out.println();
  }

  private static void cacheAsidePattern() {
    Database db = new Database();
    db.seed("post:1", "v1");
    Cache cache = new Cache(10, new LruPolicy());
    CacheAside store = new CacheAside(cache, db);
    store.read("post:1");
    store.write("post:1", "v2");
    String after = store.read("post:1");
    System.out.println(
        "  cache-aside : write deletes key -> read-after-write = MISS, value="
            + after
            + " (fresh); db reads="
            + db.reads()
            + " writes="
            + db.writes()
            + " (extra read to repopulate)");
  }

  private static void writeThroughPattern() {
    Database db = new Database();
    db.seed("post:1", "v1");
    Cache cache = new Cache(10, new LruPolicy());
    WriteThrough store = new WriteThrough(cache, db);
    store.read("post:1");
    store.write("post:1", "v2");
    long readsBefore = db.reads();
    String after = store.read("post:1");
    boolean servedFromCache = db.reads() == readsBefore;
    System.out.println(
        "  write-through: read-after-write = "
            + (servedFromCache ? "HIT" : "MISS")
            + ", value="
            + after
            + " (fresh); db reads="
            + db.reads()
            + " writes="
            + db.writes()
            + " (every write syncs cache+DB)");
  }

  private static void writeBackPattern() {
    Database db = new Database();
    db.seed("post:1", "v1");
    Cache cache = new Cache(10, new LruPolicy());
    WriteBack store = new WriteBack(cache, db);
    store.read("post:1");
    store.write("post:1", "v2");
    System.out.println(
        "  write-back  : cache="
            + store.read("post:1")
            + " (fast ACK) but DB still="
            + db.peek("post:1")
            + " pendingFlush="
            + store.pendingFlush()
            + " writes="
            + db.writes());
    store.flush();
    System.out.println(
        "               after flush -> DB=" + db.peek("post:1") + " writes=" + db.writes());

    Database db2 = new Database();
    db2.seed("post:1", "v1");
    WriteBack crashed = new WriteBack(new Cache(10, new LruPolicy()), db2);
    crashed.write("post:1", "v2");
    crashed.crash();
    System.out.println(
        "               CRASH before flush -> DB="
            + db2.peek("post:1")
            + " (write LOST: only for tolerable-loss data)");
  }

  private static void hitRatio() {
    System.out.println("=== HIT RATIO: DB load = misses (skewed reads, cache-aside LRU) ===");
    Database db = new Database();
    Cache cache = new Cache(100, new LruPolicy());
    CacheAside store = new CacheAside(cache, db);
    Random random = new Random(42);
    int reads = 10_000;
    IntStream.range(0, reads)
        .forEach(
            i -> {
              int key = random.nextDouble() < 0.92 ? random.nextInt(80) : random.nextInt(5000);
              store.read("key:" + key);
            });
    double h = cache.hitRatio();
    double blended = h * 1.0 + (1 - h) * 100.0;
    System.out.println("  reads=" + reads + " hits=" + cache.hits() + " misses=" + cache.misses());
    System.out.println(
        "  hit ratio="
            + String.format("%.1f%%", h * 100)
            + " -> DB saw "
            + db.reads()
            + " reads (= misses), "
            + String.format("%.1fx", 1.0 / (1 - h))
            + " fewer than uncached");
    System.out.println(
        "  blended latency = h*1ms + (1-h)*100ms = " + String.format("%.1f ms", blended));
  }
}
