# broker

An in-memory Kafka-style log broker: partitioned append-only logs, consumer groups,
at-least-once delivery with idempotent consumption, and offset-based replay.

## Mechanism
- `Topic` -> `Partition`s (append-only logs). `partitionFor(key)` = FNV-hash mod N, so
  the same key always lands in the same partition -> per-key ordering.
- `ConsumerGroup` tracks a committed offset per partition; `poll` reads forward from it,
  `commit` advances it. Different groups read the same log independently.
- **At-least-once** — process then commit. A crash after processing but before commit
  re-delivers the record on restart. A `messageId`-keyed dedup set turns at-least-once
  delivery into an exactly-once *effect*.
- **Replay** — records are not deleted on read, so a brand-new group reads history from
  offset 0.

## Edge cases shown
- order-42's created/paid/shipped stay ordered within their partition; no global order.
- One group divides partitions among members (queue); a second group sees every record
  (pub-sub across groups).
- Naive consumer double-applies the redelivered offset; idempotent consumer applies once.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.broker.BrokerDemo
```
