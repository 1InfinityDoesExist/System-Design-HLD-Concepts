# Consistency Models — Strong vs Eventual

A runnable demo of quorum consistency: how `N`, `W`, `R` decide whether a read is guaranteed fresh.

## What the code does

- **`VersionedValue`** — `(value, version)`; a higher version is newer.
- **`Replica`** — one node's key/value store; `write` keeps the highest version it has seen
  (monotonic), so a replica never goes backwards.
- **`QuorumStore`** — `N` replicas with a write quorum `W` and read quorum `R`:
  - `write` sends the new version to the first `W` replicas (others lag).
  - `read` reads the last `R` replicas and returns the **highest version** seen.
  - `strong()` is `W + R > N` — the quorum-overlap rule that guarantees the read set intersects the
    write set, so the read always sees the latest write.
  - `readWithRepair` performs **read-repair**: after reading, it writes the latest value back to the
    read set, healing any replica that lagged.
  - `readYourWrites` routes the read to the write side, giving the session-guarantee of seeing your
    own write even when the default read could be stale.
- **`ReadResult`** — the value returned plus which replicas answered.

Written in the Streams style (`IntStream`, `map/filter/max`, `forEach`) with no comments.

## Run

```
mvn -q -o compile
java -cp consistency/target/classes com.codivora.education.hld.consistency.ConsistencyDemo
```

## What the demo shows

- **A** strong consistency when `W+R>N` (read sees v2);
- **B** the stale-read window when `W+R<=N`, and how read-your-writes avoids it;
- **C** read-repair healing a lagging replica.
