# load-balancer

Demonstrates the four load-balancing strategies from the Scalability chapter and why
consistent hashing beats mod-N when the fleet changes.

## Mechanism
- `LoadBalancingStrategy` — one interface, four implementations:
  - `RoundRobinStrategy` — cycles servers; even request COUNT, blind to cost.
  - `LeastConnectionsStrategy` — routes to the least-loaded server; self-corrects for
    variable request cost, giving even LOAD.
  - `WeightedRoundRobinStrategy` — expands each server by its weight; count is
    capacity-proportional (heterogeneous fleet / canary %).
  - `ConsistentHashStrategy` over a `HashRing` (TreeMap of hash -> node, virtual
    nodes) — same key always routes to the same server (cache locality/affinity).
- `HashRing` — FNV-1a 64-bit hash, clockwise `ceilingEntry` lookup, virtual nodes for
  even spread; `addNode`/`removeNode` move only the affected arc.

## Edge cases shown
- Round-robin gives even count but the cost-10 requests all pile on web-1 (load skew);
  least-connections rebalances the same stream.
- Adding web-4 (3 -> 4 nodes): mod-N remaps ~75% of 10k keys (cache stampede) while
  the ring remaps only ~25% (~1/N).

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.lb.LoadBalancerDemo
```
