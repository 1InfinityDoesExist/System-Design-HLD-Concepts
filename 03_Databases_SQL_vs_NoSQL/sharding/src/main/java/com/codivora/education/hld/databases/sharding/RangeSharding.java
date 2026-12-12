package com.codivora.education.hld.databases.sharding;

final class RangeSharding implements ShardStrategy {

  private final int shardCount;
  private final long rangeSize;

  RangeSharding(int shardCount, long keySpace) {
    if (shardCount <= 0) throw new IllegalArgumentException("shardCount must be positive");
    if (keySpace <= 0) throw new IllegalArgumentException("keySpace must be positive");
    this.shardCount = shardCount;
    this.rangeSize = (keySpace + shardCount - 1) / shardCount;
  }

  @Override
  public String name() {
    return "range";
  }

  @Override
  public int shardFor(long key) {
    return (int) Math.min(key / rangeSize, shardCount - 1);
  }
}
