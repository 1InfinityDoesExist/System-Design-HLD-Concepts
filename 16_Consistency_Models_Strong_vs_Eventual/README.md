# Consistency Models — Spring Boot Examples

The quorum machinery behind strong vs eventual consistency, as a runnable demo.

## Modules

- `consistency` — an `N`/`W`/`R` quorum store showing strong consistency when `W+R>N`, the
  stale-read window when `W+R<=N`, read-repair, and read-your-writes. Plain Java, Streams style,
  with a `main()` demo.

## Build

```
mvn -q -o compile
```

Then run the demo:

```
cd consistency
java -cp target/classes com.codivora.education.hld.consistency.ConsistencyDemo
```
