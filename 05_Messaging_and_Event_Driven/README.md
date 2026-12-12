# 05 · Messaging & Event-Driven — runnable demo

- **broker** — in-memory partitioned log with per-key ordering, consumer groups
  (queue within a group, pub-sub across groups), at-least-once delivery + idempotent
  consumption, and offset-based replay.

## Build & run
```
mvn -q -o compile
java -cp broker/target/classes com.codivora.education.hld.broker.BrokerDemo
```
