# lsm-store — Log-Structured Merge-Tree

A focused, runnable demo of the **LSM-tree** write path from the chapter's
"LSM-tree vs B-tree" and "physical write path / WAL" sections. It is a plain-Java
`main()` that prints a step-by-step trace of the core mechanism.

## What it demonstrates
1. **Write path** — every write is appended to a **WAL** (durability) and inserted
   into a sorted in-memory **memtable**; acked from RAM, zero random disk IO.
2. **Flush** — a full memtable is written as one immutable, sorted **SSTable**
   (one sequential write) and the WAL is recycled.
3. **Overwrite = shadowing** — a new value lives in a newer SSTable; the newest
   version wins, the old one is dead weight until compaction.
4. **Read path** — check memtable, then newest→oldest SSTables; each SSTable has a
   **Bloom filter** (skip files that lack the key) and a **sparse index**
   (narrow the scan), bounding read amplification.
5. **Delete = tombstone** — a delete is a marker, not an in-place removal; it
   shadows older values until compaction drops it.
6. **Compaction** — merge-sort SSTables into fewer, larger files, dropping
   overwritten keys and tombstones (reclaims space, cuts read fan-out).
7. **Amplification trade** — you optimise at most two of {read, write, space};
   the demo prints measured write amplification (compaction rewrites), read
   fan-out, and reclaimed dead rows. B-tree flips the trade.
8. **Crash + WAL replay** — the RAM memtable is lost on crash; replaying the WAL
   restores every acknowledged write.
9. **Bloom filter** — no false negatives, ~1% false positives at 10 bits/key
   (measured live).

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.storage.LsmStoreDemo
# or: mvn -q -o exec:java
```

## Key files
- `LsmStore` — orchestrates WAL, memtable, SSTables, flush, compaction, reads.
- `MemTable` — sorted in-memory write buffer (TreeMap).
- `SsTable` — immutable sorted file with a Bloom filter + sparse index.
- `BloomFilter` — double-hashed bit set sized by bits-per-key.
- `WriteAheadLog` — append/replay/truncate for durability + crash recovery.
