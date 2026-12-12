package com.codivora.education.hld.dataintensive;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

final class LambdaView {
  private final List<SalesRecord> log = new ArrayList<>();
  private Map<String, Long> batchView = Map.of();
  private int batchOffset = 0;

  void append(SalesRecord record) {
    log.add(record);
  }

  void runBatch() {
    batchView = aggregate(log);
    batchOffset = log.size();
  }

  Map<String, Long> speedView() {
    return aggregate(log.subList(batchOffset, log.size()));
  }

  Map<String, Long> servingView() {
    Map<String, Long> merged = new TreeMap<>(batchView);
    speedView().forEach((region, amount) -> merged.merge(region, amount, Long::sum));
    return merged;
  }

  private static Map<String, Long> aggregate(List<SalesRecord> records) {
    return records.stream()
        .collect(
            Collectors.groupingBy(
                SalesRecord::region, Collectors.summingLong(SalesRecord::amount)));
  }
}
