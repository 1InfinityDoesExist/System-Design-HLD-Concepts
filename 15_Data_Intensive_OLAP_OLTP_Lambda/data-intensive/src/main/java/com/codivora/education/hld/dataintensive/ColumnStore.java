package com.codivora.education.hld.dataintensive;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.IntStream;

final class ColumnStore {
  private final List<String> regionColumn = new ArrayList<>();
  private final List<Long> amountColumn = new ArrayList<>();
  private final int blockSize;

  ColumnStore(int blockSize) {
    this.blockSize = blockSize;
  }

  void load(List<SalesRecord> records) {
    records.forEach(
        record -> {
          regionColumn.add(record.region());
          amountColumn.add(record.amount());
        });
  }

  AggResult sumAmountByRegion(String region) {
    List<int[]> scanned =
        blockRanges().stream()
            .filter(
                block -> new HashSet<>(regionColumn.subList(block[0], block[1])).contains(region))
            .toList();
    int cellsRead = scanned.stream().mapToInt(block -> (block[1] - block[0]) * 2).sum();
    long sum =
        scanned.stream()
            .flatMapToInt(block -> IntStream.range(block[0], block[1]))
            .filter(index -> regionColumn.get(index).equals(region))
            .mapToLong(amountColumn::get)
            .sum();
    return new AggResult(sum, cellsRead);
  }

  private List<int[]> blockRanges() {
    return IntStream.iterate(0, start -> start < regionColumn.size(), start -> start + blockSize)
        .mapToObj(start -> new int[] {start, Math.min(start + blockSize, regionColumn.size())})
        .toList();
  }
}
