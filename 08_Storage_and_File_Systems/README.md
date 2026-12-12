# Storage & File Systems — runnable examples

Aggregator for chapter 08. Focused demos of the storage mechanisms interviews probe.

## Modules
- **lsm-store** — LSM-tree: WAL + memtable → immutable SSTable flush → compaction,
  with Bloom filters, tombstones, crash/WAL replay, and the read/write/space
  amplification trade-off.

## Build & run
```
mvn -q -o compile
cd lsm-store && java -cp target/classes com.codivora.education.hld.storage.LsmStoreDemo
```
Parent: `spring-boot-starter-parent:3.5.16`, Java 21, groupId `com.codivora.education`.
