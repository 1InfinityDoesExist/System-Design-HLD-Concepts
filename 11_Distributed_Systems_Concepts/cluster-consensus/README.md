# cluster-consensus — quorum, Raft-lite, fencing

Plain-Java demo of chapter 11's consensus, quorum, and leader-election sections.

## Demonstrates
1. Quorum `W+R>N`: write and read sets are forced to overlap (fresh read);
   `W=1,R=1` can return stale data.
2. Why clusters are odd-sized: majority = floor(N/2)+1; N=4 tolerates only 1, like N=3.
3. A simplified Raft: commit-on-majority, leader crash, re-election, and Leader
   Completeness (a laggard missing the committed entry cannot win).
4. Fencing tokens: a paused-then-resumed old leader's stale-token write is rejected.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.distributed.consensus.ConsensusDemo
```
