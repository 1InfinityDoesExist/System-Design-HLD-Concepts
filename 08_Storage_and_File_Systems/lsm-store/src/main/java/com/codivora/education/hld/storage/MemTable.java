package com.codivora.education.hld.storage;

import java.util.Collection;
import java.util.Optional;
import java.util.TreeMap;

public final class MemTable {
  private final TreeMap<String, Row> rows = new TreeMap<>();

  public void put(Row row) {
    rows.put(row.key(), row);
  }

  public Optional<Row> get(String key) {
    return Optional.ofNullable(rows.get(key));
  }

  public Collection<Row> sortedRows() {
    return rows.values();
  }

  public int size() {
    return rows.size();
  }

  public boolean isEmpty() {
    return rows.isEmpty();
  }

  public void clear() {
    rows.clear();
  }
}
