package com.codivora.education.hld.storage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

public final class LsmStore {
  private final WriteAheadLog wal;
  private final MemTable memTable = new MemTable();
  private final List<SsTable> ssTables = new ArrayList<>();
  private final int memTableMaxEntries;
  private final int bloomBitsPerKey;
  private long nextSsTableId = 0;
  private long flushCount = 0;
  private long compactionCount = 0;
  private long compactionRowsRewritten = 0;

  public LsmStore(Path walPath, int memTableMaxEntries, int bloomBitsPerKey) {
    if (memTableMaxEntries < 1 || bloomBitsPerKey < 1) {
      throw new IllegalArgumentException("memtable size and bloom bits must be positive");
    }
    this.wal = new WriteAheadLog(walPath);
    this.memTableMaxEntries = memTableMaxEntries;
    this.bloomBitsPerKey = bloomBitsPerKey;
  }

  public boolean put(String key, String value) {
    return apply(Row.live(key, value));
  }

  public boolean delete(String key) {
    return apply(Row.tombstone(key));
  }

  private boolean apply(Row row) {
    wal.append(row);
    memTable.put(row);
    if (memTable.size() >= memTableMaxEntries) {
      flush();
      return true;
    }
    return false;
  }

  public void flush() {
    if (memTable.isEmpty()) {
      return;
    }
    SsTable table =
        SsTable.flushFrom(nextSsTableId++, new ArrayList<>(memTable.sortedRows()), bloomBitsPerKey);
    ssTables.add(table);
    memTable.clear();
    wal.truncate();
    flushCount++;
  }

  public ReadTrace get(String key) {
    Optional<Row> inMem = memTable.get(key);
    if (inMem.isPresent()) {
      Row row = inMem.get();
      Optional<String> value = row.tombstone() ? Optional.empty() : Optional.of(row.value());
      return new ReadTrace(key, value, true, 0, 0, 0, 0);
    }
    int consulted = 0;
    int bloomSkips = 0;
    int diskReads = 0;
    int falsePositives = 0;
    for (int i = ssTables.size() - 1; i >= 0; i--) {
      SsTable table = ssTables.get(i);
      consulted++;
      if (!table.mightContain(key)) {
        bloomSkips++;
        continue;
      }
      diskReads++;
      Optional<Row> found = table.find(key);
      if (found.isEmpty()) {
        falsePositives++;
        continue;
      }
      Row row = found.get();
      Optional<String> value = row.tombstone() ? Optional.empty() : Optional.of(row.value());
      return new ReadTrace(key, value, false, consulted, bloomSkips, diskReads, falsePositives);
    }
    return new ReadTrace(
        key, Optional.empty(), false, consulted, bloomSkips, diskReads, falsePositives);
  }

  public CompactionResult compact() {
    if (ssTables.size() < 2) {
      return new CompactionResult(ssTables.size(), ssTables.size(), 0, 0, 0);
    }
    int filesBefore = ssTables.size();
    int entriesBefore = ssTables.stream().mapToInt(SsTable::entryCount).sum();
    TreeMap<String, Row> merged = new TreeMap<>();
    long rewritten = 0;
    for (int i = ssTables.size() - 1; i >= 0; i--) {
      for (Row row : ssTables.get(i).allRows()) {
        rewritten++;
        merged.putIfAbsent(row.key(), row);
      }
    }
    List<Row> survivors = new ArrayList<>();
    for (Row row : merged.values()) {
      if (!row.tombstone()) {
        survivors.add(row);
      }
    }
    ssTables.clear();
    int entriesAfter = survivors.size();
    if (!survivors.isEmpty()) {
      ssTables.add(SsTable.flushFrom(nextSsTableId++, survivors, bloomBitsPerKey));
    }
    compactionCount++;
    compactionRowsRewritten += rewritten;
    return new CompactionResult(
        filesBefore, ssTables.size(), entriesBefore, entriesAfter, rewritten);
  }

  public void dropMemTableSimulatingCrash() {
    memTable.clear();
  }

  public List<Row> recoverMemTableFromWal() {
    List<Row> replayed = wal.replay();
    for (Row row : replayed) {
      memTable.put(row);
    }
    return replayed;
  }

  public int ssTableCount() {
    return ssTables.size();
  }

  public int totalStoredEntries() {
    return ssTables.stream().mapToInt(SsTable::entryCount).sum() + memTable.size();
  }

  public int liveStoredEntries() {
    int distinctLive = distinctVisibleKeys().size();
    return distinctLive;
  }

  public List<String> distinctVisibleKeys() {
    TreeMap<String, Boolean> visible = new TreeMap<>();
    for (int i = 0; i < ssTables.size(); i++) {
      for (Row row : ssTables.get(i).allRows()) {
        visible.put(row.key(), !row.tombstone());
      }
    }
    for (Row row : memTable.sortedRows()) {
      visible.put(row.key(), !row.tombstone());
    }
    List<String> keys = new ArrayList<>();
    visible.forEach(
        (key, live) -> {
          if (live) {
            keys.add(key);
          }
        });
    return keys;
  }

  public long flushCount() {
    return flushCount;
  }

  public long compactionCount() {
    return compactionCount;
  }

  public long compactionRowsRewritten() {
    return compactionRowsRewritten;
  }

  public int memTableSize() {
    return memTable.size();
  }

  public List<String> ssTableSummaries() {
    List<String> summaries = new ArrayList<>();
    for (SsTable table : ssTables) {
      summaries.add(
          String.format(
              "SSTable#%d keys=[%s] entries=%d live=%d tombstones=%d sparseIndex=%d",
              table.id(),
              table.keyRange(),
              table.entryCount(),
              table.liveCount(),
              table.tombstoneCount(),
              table.sparseIndexSize()));
    }
    return summaries;
  }
}
