package com.codivora.education.hld.dataintensive;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

final class RowStore {
  private static final int FIELDS_PER_ROW = 4;
  private final Map<String, SalesRecord> byId = new LinkedHashMap<>();

  void insert(SalesRecord record) {
    byId.put(record.id(), record);
  }

  Optional<SalesRecord> get(String id) {
    return Optional.ofNullable(byId.get(id));
  }

  AggResult sumAmountByRegion(String region) {
    long sum =
        byId.values().stream()
            .filter(record -> record.region().equals(region))
            .mapToLong(SalesRecord::amount)
            .sum();
    return new AggResult(sum, byId.size() * FIELDS_PER_ROW);
  }
}
