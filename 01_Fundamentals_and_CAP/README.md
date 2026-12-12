# 01 · Fundamentals & the CAP Theorem — runnable demo

- **cap-quorum** — quorum dial (W+R>N overlap by pigeonhole) plus a partition
  simulation showing the CP (refuse) vs AP (serve stale) choice and post-heal
  read-repair reconciliation.

## Build & run
```
mvn -q -o compile
java -cp cap-quorum/target/classes com.codivora.education.hld.cap.CapQuorumDemo
```
