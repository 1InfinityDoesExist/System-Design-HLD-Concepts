# cap-quorum

Turns the CAP theorem into arithmetic and a runnable partition simulation. Shows the
quorum dial (W+R>N) and the C-vs-A choice that opens only during a network partition.

## Mechanism
- `QuorumCluster` of N versioned `Replica`s; each write carries a monotonic version,
  each replica keeps newest-wins on merge.
- **Quorum overlap** — write set = first W nodes, read set = last R nodes. When
  `W+R>N` the sets must share a node (pigeonhole), so the read sees the latest write;
  when `W+R<=N` they can be disjoint and the read is stale.
- **Partition C-vs-A** — the cluster splits majority `{0,1}` | minority `{2}`; a write
  lands on the majority. A read from the minority side:
  - `Posture.CP` refuses (can't meet the quorum) — consistent but unavailable.
  - `Posture.AP` answers stale — available but inconsistent.
- **Reconciliation** — after heal, `readRepair` converges replicas (the AP invoice:
  hinted handoff / read-repair).

## Edge cases shown
- W2/R2 (overlap, fresh), W3/R1 (read-fast, fresh), W1/R1 (disjoint, STALE then fixed
  by read-repair).
- Minority side: CP refuses vs AP serves stale; majority side stays fresh.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.cap.CapQuorumDemo
```
