package com.codivora.education.hld.databases.sharding;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class ShardedTable {

  private final ShardStrategy strategy;
  private final List<TreeMap<Long, String>> shards = new ArrayList<>();

  ShardedTable(ShardStrategy strategy, int shardCount) {
    this.strategy = strategy;
    IntStream.range(0, shardCount).forEach(i -> shards.add(new TreeMap<>()));
  }

  void insert(long key, String row) {
    shards.get(strategy.shardFor(key)).put(key, row);
  }

  List<Integer> shardSizes() {
    return shards.stream().map(TreeMap::size).collect(Collectors.toList());
  }

  RangeQueryResult rangeQuery(long lo, long hi) {
    List<Integer> hits =
        shards.stream()
            .map(shard -> shard.subMap(lo, true, hi, true).size())
            .filter(size -> size > 0)
            .toList();
    int touched = hits.size();
    int matched = hits.stream().mapToInt(Integer::intValue).sum();
    return new RangeQueryResult(matched, touched, shards.size());
  }

  String strategyName() {
    return strategy.name();
  }
}
