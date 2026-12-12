# sharding

Sharding by key: hash vs range partitioning, the sequential-key hot shard, range-query
locality, plus a replication-lag note.

## Mechanism
- `ShardStrategy` — `HashSharding` (mix then mod: even spread) vs `RangeSharding`
  (contiguous key ranges: scans stay local).
- `ShardedTable` — routes rows to `shardCount` per-shard sorted maps; `rangeQuery`
  reports rows matched and how many shards were touched (scatter-gather detector).
- `LeaderFollowerStore` — async replication: a write hits the leader, the follower lags
  until `replicate()`; shows the read-your-writes anomaly and the pin-to-leader fix.

## Edge cases shown
- Newest write burst (ids 901..1000): hash spreads across all shards; range dumps all
  100 on the last shard (hot shard).
- `id BETWEEN 400 AND 450`: range = single-shard local scan; hash = scatter-gather.
- Async replica returns a stale balance right after a write (read-your-writes).

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.databases.sharding.ShardingDemo
```
