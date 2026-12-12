# Data-Intensive Systems — Spring Boot Examples

The core mechanisms behind OLTP vs OLAP and the Lambda architecture, as a runnable demo.

## Modules

- `data-intensive` — a row store (OLTP) vs a columnar store with block data-skipping (OLAP) on the
  same aggregate, plus a Lambda-architecture batch layer + speed layer reconciled into a serving
  view. Plain Java, Streams style, with a `main()` demo.

## Build

```
mvn -q -o compile
```

Then run the demo:

```
cd data-intensive
java -cp target/classes com.codivora.education.hld.dataintensive.DataIntensiveDemo
```
