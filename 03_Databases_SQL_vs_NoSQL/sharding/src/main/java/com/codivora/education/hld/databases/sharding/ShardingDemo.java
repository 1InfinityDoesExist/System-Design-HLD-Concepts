package com.codivora.education.hld.databases.sharding;

public final class ShardingDemo {

  private static final int SHARDS = 4;
  private static final long KEY_SPACE = 1000;

  private ShardingDemo() {}

  public static void main(String[] args) {
    hotShardOnSequentialKeys();
    rangeQueryLocality();
    replicationLag();
  }

  private static void hotShardOnSequentialKeys() {
    System.out.println("=== SHARD KEY: newest write burst (ids 901..1000), 4 shards ===");
    ShardedTable hash = new ShardedTable(new HashSharding(SHARDS), SHARDS);
    ShardedTable range = new ShardedTable(new RangeSharding(SHARDS, KEY_SPACE), SHARDS);
    for (long id = 901; id <= 1000; id++) {
      hash.insert(id, "row" + id);
      range.insert(id, "row" + id);
    }
    System.out.println("  hash : " + hash.shardSizes() + "  -> spread evenly, no hot shard");
    System.out.println(
        "  range: " + range.shardSizes() + "  -> sequential keys all land on the last shard (HOT)");
    System.out.println();
  }

  private static void rangeQueryLocality() {
    System.out.println("=== RANGE QUERY id BETWEEN 400 AND 450 (full table ids 0..999) ===");
    ShardedTable hash = new ShardedTable(new HashSharding(SHARDS), SHARDS);
    ShardedTable range = new ShardedTable(new RangeSharding(SHARDS, KEY_SPACE), SHARDS);
    for (long id = 0; id < KEY_SPACE; id++) {
      hash.insert(id, "row" + id);
      range.insert(id, "row" + id);
    }
    print(hash.rangeQuery(400, 450), hash.strategyName());
    print(range.rangeQuery(400, 450), range.strategyName());
    System.out.println();
  }

  private static void print(RangeQueryResult r, String name) {
    System.out.println(
        "  "
            + name
            + ": matched "
            + r.matchedRows()
            + " rows across "
            + r.shardsTouched()
            + "/"
            + r.shardCount()
            + " shards -> "
            + (r.scatterGather() ? "SCATTER-GATHER (fan out to all)" : "single-shard local scan"));
  }

  private static void replicationLag() {
    System.out.println("=== REPLICATION NOTE: async leader-follower + read-your-writes ===");
    LeaderFollowerStore store = new LeaderFollowerStore();
    store.write("balance", "500");
    store.replicate();
    System.out.println("  initial: balance=500 on leader and follower");
    store.write("balance", "300");
    System.out.println("  write balance=300 to leader (follower not yet replicated)");
    System.out.println(
        "  read follower -> "
            + store.readFollower("balance")
            + "  (STALE: replication lag = read-your-writes anomaly)");
    System.out.println("  fix: pin read to leader -> " + store.readLeader("balance") + "  (fresh)");
    store.replicate();
    System.out.println("  after replicate, read follower -> " + store.readFollower("balance"));
  }
}
