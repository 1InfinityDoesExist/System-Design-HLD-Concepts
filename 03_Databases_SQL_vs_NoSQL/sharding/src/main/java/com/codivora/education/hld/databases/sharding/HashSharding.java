package com.codivora.education.hld.databases.sharding;

final class HashSharding implements ShardStrategy {

  private final int shardCount;

  HashSharding(int shardCount) {
    if (shardCount <= 0) throw new IllegalArgumentException("shardCount must be positive");
    this.shardCount = shardCount;
  }

  @Override
  public String name() {
    return "hash";
  }

  @Override
  public int shardFor(long key) {
    long mixed = key * 0x9e3779b97f4a7c15L;
    mixed ^= (mixed >>> 32);
    return (int) Math.floorMod(mixed, shardCount);
  }
}
