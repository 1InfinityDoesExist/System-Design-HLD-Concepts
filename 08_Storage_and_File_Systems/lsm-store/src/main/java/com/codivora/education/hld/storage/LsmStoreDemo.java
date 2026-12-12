package com.codivora.education.hld.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class LsmStoreDemo {
  private LsmStoreDemo() {}

  public static void main(String[] args) {
    Path dir = createScratchDir();
    LsmStore store = new LsmStore(dir.resolve("main.wal"), 4, 10);

    writePathAndFlush(store);
    overwriteAndShadowing(store);
    readPathWithBloom(store);
    tombstoneDelete(store);
    compactionDrill(store);
    amplificationSummary(store);
    crashAndReplay(dir);
    bloomFalsePositiveDrill();
  }

  private static void writePathAndFlush(LsmStore store) {
    section("1. Write path: WAL append + sorted memtable insert, flush to immutable SSTable");
    print("memtable threshold = 4 entries (tiny for the demo; real LSM ~64MB)");
    putAndReport(store, "u03", "alice");
    putAndReport(store, "u01", "bob");
    putAndReport(store, "u07", "carol");
    print("three writes acked from RAM+WAL, zero random disk IO; memtable stays sorted");
    putAndReport(store, "u05", "dave");
    print("4th write filled the memtable -> flushed as one sequential SSTable, WAL recycled");
    putAndReport(store, "u09", "erin");
    putAndReport(store, "u02", "frank");
    putAndReport(store, "u11", "grace");
    putAndReport(store, "u04", "heidi");
    putAndReport(store, "u06", "ivan");
    putAndReport(store, "u10", "judy");
    putAndReport(store, "u08", "mallory");
    putAndReport(store, "u01", "bob-v2");
    print(
        "sstables on disk = "
            + store.ssTableCount()
            + ", memtable entries = "
            + store.memTableSize());
    store.ssTableSummaries().forEach(LsmStoreDemo::print);
  }

  private static void overwriteAndShadowing(LsmStore store) {
    section("2. Overwrite = new version shadows old (no in-place edit)");
    print("u01 was written 'bob' (older SSTable) then 'bob-v2' (newer SSTable)");
    ReadTrace trace = store.get("u01");
    print(trace.describe());
    print("newest SSTable wins; the stale 'bob' is dead weight until compaction reclaims it");
  }

  private static void readPathWithBloom(LsmStore store) {
    section("3. Read path: memtable, then newest->oldest SSTables, Bloom filter skips misses");
    print(store.get("u01").describe());
    print(store.get("u02").describe());
    print(
        store.get("u99").describe() + "  <- absent key, Bloom filters skip files (few disk reads)");
  }

  private static void tombstoneDelete(LsmStore store) {
    section("4. Delete = tombstone marker (not an in-place removal)");
    store.delete("u07");
    store.put("u12", "trent");
    print("deleted u07 -> a tombstone row now lives in the memtable");
    print(store.get("u07").describe() + "  <- read stops at the tombstone, returns not found");
    print("the older 'carol' value still sits in SSTable#0, shadowed until compaction drops it");
  }

  private static void compactionDrill(LsmStore store) {
    section("5. Compaction: merge-sort SSTables, drop overwritten keys + tombstones");
    store.flush();
    print("flushed memtable (u07 tombstone + u12) so the tombstone reaches a file");
    print(
        "before: sstables="
            + store.ssTableCount()
            + " storedEntries="
            + store.totalStoredEntries()
            + " liveKeys="
            + store.liveStoredEntries());
    store.ssTableSummaries().forEach(LsmStoreDemo::print);
    CompactionResult result = store.compact();
    print(
        "after : sstables="
            + store.ssTableCount()
            + " storedEntries="
            + store.totalStoredEntries()
            + " liveKeys="
            + store.liveStoredEntries());
    store.ssTableSummaries().forEach(LsmStoreDemo::print);
    print(
        "files "
            + result.filesBefore()
            + " -> "
            + result.filesAfter()
            + ", entries "
            + result.entriesBefore()
            + " -> "
            + result.entriesAfter()
            + " (reclaimed "
            + result.entriesReclaimed()
            + " dead rows)");
    print(
        "compaction rewrote "
            + result.rowsRewritten()
            + " rows of background IO = the LSM write amplification");
  }

  private static void amplificationSummary(LsmStore store) {
    section("6. The amplification trade: optimise at most TWO of {read, write, space}");
    print(
        "READ  amp: a lookup fans out across levels; after compaction a miss now consults "
            + store.ssTableCount()
            + " file(s), softened by Bloom filters");
    print(
        "WRITE amp: ingest was sequential+cheap, but compaction rewrote "
            + store.compactionRowsRewritten()
            + " rows across "
            + store.compactionCount()
            + " run(s)");
    print("SPACE amp: overwritten values + tombstones waste space until compaction reclaims them");
    print(
        "B-tree flips the trade: in-place writes (random, write-heavy) for low read amplification");
    print(store.get("u07").describe() + "  <- deleted key stays gone after compaction");
    print(store.get("u01").describe() + "  <- overwrite kept the newest value after compaction");
  }

  private static void crashAndReplay(Path dir) {
    section("7. Durability: crash loses the RAM memtable, WAL replay restores acked writes");
    LsmStore store = new LsmStore(dir.resolve("crash.wal"), 10, 10);
    store.put("s01", "session-A");
    store.put("s02", "session-B");
    store.put("s03", "session-C");
    print("3 writes acked and in the WAL, not yet flushed; " + store.get("s02").describe());
    store.dropMemTableSimulatingCrash();
    print("CRASH: memtable (RAM) gone -> " + store.get("s02").describe());
    List<Row> replayed = store.recoverMemTableFromWal();
    print("replayed " + replayed.size() + " WAL records on restart");
    print("recovered -> " + store.get("s02").describe() + "  (nothing acknowledged is lost)");
  }

  private static void bloomFalsePositiveDrill() {
    section("8. Bloom filter: no false negatives, ~1% false positives at 10 bits/key");
    int keys = 200;
    BloomFilter filter = BloomFilter.forKeys(keys, 10);
    for (int i = 0; i < keys; i++) {
      filter.add("present-" + i);
    }
    int falseNegatives = 0;
    for (int i = 0; i < keys; i++) {
      if (!filter.mightContain("present-" + i)) {
        falseNegatives++;
      }
    }
    int probes = 100_000;
    int falsePositives = 0;
    for (int i = 0; i < probes; i++) {
      if (filter.mightContain("absent-" + i)) {
        falsePositives++;
      }
    }
    print(
        "filter sizing: " + filter.numBits() + " bits, " + filter.numHashes() + " hash functions");
    print("false negatives on " + keys + " present keys = " + falseNegatives + " (always 0)");
    print(
        String.format(
            "false positives on %d absent probes = %d (%.2f%% ~ the 1%% design target)",
            probes, falsePositives, 100.0 * falsePositives / probes));
  }

  private static void putAndReport(LsmStore store, String key, String value) {
    boolean flushed = store.put(key, value);
    print(
        String.format(
            "PUT %-4s=%-8s -> memtable=%d entries, sstables=%d%s",
            key,
            value,
            store.memTableSize(),
            store.ssTableCount(),
            flushed ? "  (flush triggered)" : ""));
  }

  private static Path createScratchDir() {
    try {
      return Files.createTempDirectory("lsm-demo-");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
