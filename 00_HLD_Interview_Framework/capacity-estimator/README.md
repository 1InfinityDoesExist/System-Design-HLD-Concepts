# capacity-estimator

Back-of-envelope capacity estimator for HLD step 2 (Estimation). Turns a workload
description into QPS, storage, bandwidth and cache numbers, and — crucially — ends
every number in a **design conclusion**.

## Mechanism
- `WorkloadInput` — DAU, requests/user/day, read:write ratio, payload, retention,
  peak factor, replication factor, cache hot fraction (fail-fast validation).
- `CapacityEstimator` — one day is ~10^5 s, so `QPS = requests/day / 86,400`, then
  `peakQPS = avgQPS x peakFactor`; splits read vs write QPS from the ratio; derives
  storage/day, storage/year (x replication), retention storage, ingress/egress
  bandwidth, and the hot working-set cache size (80/20 rule).
- `buildConclusions` — maps numbers to decisions: `<=12K` peak QPS = one DB;
  `12K..100K` = replicas + cache; `>100K` = shard; read-heavy = cache + fan-out;
  `>1 TB/yr` = tiered/sharded storage; large egress = CDN.

## Edge cases shown
- The 10^5-seconds-per-day trick and powers-of-ten discipline.
- Same average load with peak factor 1x vs 3x → different provisioning verdict.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.framework.estimator.CapacityEstimatorDemo
```
