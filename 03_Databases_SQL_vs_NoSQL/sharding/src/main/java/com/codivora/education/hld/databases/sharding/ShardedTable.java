package com.codivora.education.hld.databases.sharding;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

final class ShardedTable {

  private final ShardStrategy strategy;
  private final List<TreeMap<Long, String>> shards = new ArrayList<>();

  ShardedTable(ShardStrategy strategy, int shardCount) {
    this.strategy = strategy;
    for (int i = 0; i < shardCount; i++) shards.add(new TreeMap<>());
  }

  void insert(long key, String row) {
    shards.get(strategy.shardFor(key)).put(key, row);
  }

  List<Integer> shardSizes() {
    List<Integer> sizes = new ArrayList<>();
    for (TreeMap<Long, String> shard : shards) sizes.add(shard.size());
    return sizes;
  }

  RangeQueryResult rangeQuery(long lo, long hi) {
    int touched = 0;
    int matched = 0;
    for (TreeMap<Long, String> shard : shards) {
      var sub = shard.subMap(lo, true, hi, true);
      if (!sub.isEmpty()) {
        touched++;
        matched += sub.size();
      }
    }
    return new RangeQueryResult(matched, touched, shards.size());
  }

  String strategyName() {
    return strategy.name();
  }
}
