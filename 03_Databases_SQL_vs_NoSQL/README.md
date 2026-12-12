# 03 · Databases: SQL vs NoSQL — runnable demos

- **sharding** — hash vs range partitioning, sequential-key hot shard, range-query
  scatter-gather, and a leader-follower replication-lag note.
- **indexing** — hash index vs sorted/range index, with `rowsExamined` making the
  big-O concrete.

## Build all
```
mvn -q -o compile
```

## Run
```
java -cp sharding/target/classes com.codivora.education.hld.databases.sharding.ShardingDemo
java -cp indexing/target/classes com.codivora.education.hld.databases.indexing.IndexingDemo
```
