package com.codivora.education.hld.storage;

import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

public final class SsTable {
  private final long id;
  private final String[] keys;
  private final Row[] rows;
  private final BloomFilter bloomFilter;
  private final TreeMap<String, Integer> sparseIndex;
  private final int sampleInterval;

  private SsTable(long id, String[] keys, Row[] rows, BloomFilter bloomFilter, int sampleInterval) {
    this.id = id;
    this.keys = keys;
    this.rows = rows;
    this.bloomFilter = bloomFilter;
    this.sampleInterval = sampleInterval;
    this.sparseIndex = buildSparseIndex(keys, sampleInterval);
  }

  public static SsTable flushFrom(long id, List<Row> sortedRows, int bitsPerKey) {
    if (sortedRows.isEmpty()) {
      throw new IllegalArgumentException("cannot flush an empty memtable");
    }
    int n = sortedRows.size();
    String[] keys = new String[n];
    Row[] rows = new Row[n];
    BloomFilter filter = BloomFilter.forKeys(n, bitsPerKey);
    for (int i = 0; i < n; i++) {
      Row row = sortedRows.get(i);
      keys[i] = row.key();
      rows[i] = row;
      filter.add(row.key());
    }
    int sampleInterval = Math.max(1, (int) Math.round(Math.sqrt(n)));
    return new SsTable(id, keys, rows, filter, sampleInterval);
  }

  public boolean mightContain(String key) {
    return bloomFilter.mightContain(key);
  }

  public Optional<Row> find(String key) {
    Integer floor = floorPosition(key);
    if (floor == null) {
      return Optional.empty();
    }
    for (int i = floor; i < keys.length && keys[i].compareTo(key) <= 0; i++) {
      if (keys[i].equals(key)) {
        return Optional.of(rows[i]);
      }
    }
    return Optional.empty();
  }

  public long id() {
    return id;
  }

  public int entryCount() {
    return keys.length;
  }

  public int liveCount() {
    int live = 0;
    for (Row row : rows) {
      if (!row.tombstone()) {
        live++;
      }
    }
    return live;
  }

  public int tombstoneCount() {
    return keys.length - liveCount();
  }

  public int sparseIndexSize() {
    return sparseIndex.size();
  }

  public int sampleInterval() {
    return sampleInterval;
  }

  public List<Row> allRows() {
    return List.of(rows);
  }

  public String keyRange() {
    return keys[0] + ".." + keys[keys.length - 1];
  }

  private Integer floorPosition(String key) {
    var entry = sparseIndex.floorEntry(key);
    return entry == null ? null : entry.getValue();
  }

  private static TreeMap<String, Integer> buildSparseIndex(String[] keys, int interval) {
    TreeMap<String, Integer> index = new TreeMap<>();
    for (int i = 0; i < keys.length; i += interval) {
      index.put(keys[i], i);
    }
    index.putIfAbsent(keys[0], 0);
    return index;
  }
}
