# Distributed Systems Concepts — runnable examples

Aggregator for chapter 11. Three focused, plain-Java demos of the chapter's core kit.

## Modules
- **consistent-hashing** — the ring + virtual nodes: `hash % N` remaps ~75% on a node
  loss while the ring moves only ~1/N; vnode load balancing, failure inheritance, and
  capacity weighting.
- **vector-clocks** — logical time: wall clocks lie, Lamport orders but hides
  concurrency, vector clocks *detect* causal-vs-concurrent, and a Dynamo cart shows
  LWW silently dropping a write that a vector merge keeps.
- **cluster-consensus** — quorum `W+R>N` overlap, why clusters are odd-sized, a
  simplified Raft election + commit-on-majority + failover with Leader Completeness,
  and fencing tokens defeating a split-brain zombie leader.

## Build & run
```
mvn -q -o compile
java -cp consistent-hashing/target/classes com.codivora.education.hld.distributed.hashing.ConsistentHashingDemo
java -cp vector-clocks/target/classes com.codivora.education.hld.distributed.clocks.VectorClockDemo
java -cp cluster-consensus/target/classes com.codivora.education.hld.distributed.consensus.ConsensusDemo
```
Parent: `spring-boot-starter-parent:3.5.16`, Java 21, groupId `com.codivora.education`.
