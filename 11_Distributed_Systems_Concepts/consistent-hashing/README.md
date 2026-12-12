# consistent-hashing — the ring + virtual nodes

Plain-Java demo of chapter 11's consistent hashing.

## Demonstrates
1. `hash % N` catastrophe: removing one of 4 nodes remaps ~75% of keys.
2. The ring bounds disruption: only the dead node's ~1/N arc moves.
3. A joining node steals ~1/(N+1) from its neighbors only.
4. Virtual nodes smooth load (max/min ratio ~99x -> ~1.1x).
5. Failure inheritance: a dead node's load spreads across many survivors.
6. Capacity weighting: 4x the vnodes -> ~4x the keys.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.distributed.hashing.ConsistentHashingDemo
```
