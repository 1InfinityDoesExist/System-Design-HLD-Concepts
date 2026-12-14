package com.codivora.education.hld.databases.indexing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

final class IndexedTable {

  private final List<Row> rows = new ArrayList<>();
  private final Map<Long, Row> hashIndex = new HashMap<>();
  private final TreeMap<Long, Row> sortedIndex = new TreeMap<>();

  void insert(Row row) {
    rows.add(row);
    hashIndex.put(row.id(), row);
    sortedIndex.put(row.id(), row);
  }

  private int logDepth() {
    return Math.max(1, (int) Math.ceil(Math.log(rows.size()) / Math.log(2)));
  }

  LookupResult fullScanPoint(long id) {
    int found = (int) rows.stream().filter(row -> row.id() == id).count();
    return LookupResult.of("full-scan point", rows.size(), found);
  }

  LookupResult hashPoint(long id) {
    boolean hit = hashIndex.containsKey(id);
    return LookupResult.of("hash-index point O(1)", 1, hit ? 1 : 0);
  }

  LookupResult sortedPoint(long id) {
    boolean hit = sortedIndex.containsKey(id);
    return LookupResult.of("sorted-index point O(log n)", logDepth(), hit ? 1 : 0);
  }

  LookupResult fullScanRange(long lo, long hi) {
    return LookupResult.of("full-scan range", rows.size(), scanCount(lo, hi));
  }

  LookupResult hashRange(long lo, long hi) {
    return LookupResult.unsupported(
        "hash-index range (no native range -> scan)", rows.size(), scanCount(lo, hi));
  }

  LookupResult sortedRange(long lo, long hi) {
    var sub = sortedIndex.subMap(lo, true, hi, true);
    return LookupResult.of(
        "sorted-index range (descend + walk leaves)", logDepth() + sub.size(), sub.size());
  }

  private int scanCount(long lo, long hi) {
    return (int) rows.stream().filter(row -> row.id() >= lo && row.id() <= hi).count();
  }

  int size() {
    return rows.size();
  }
}
