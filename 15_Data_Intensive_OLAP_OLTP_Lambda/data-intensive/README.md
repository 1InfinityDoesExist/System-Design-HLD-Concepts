# Data-Intensive Systems — OLTP, OLAP & Lambda

A runnable demo of why analytics and transactions use different storage, and how a Lambda
architecture reconciles batch and streaming.

## What the code does

- **`SalesRecord`** — one fact row `(id, region, product, amount)`.
- **`RowStore`** (OLTP) — a row-at-a-time store keyed by id: fast point `insert`/`get`, but an
  aggregate (`SUM(amount) WHERE region=...`) must read every row's every column. `cellsRead`
  reports `rows × columns`.
- **`ColumnStore`** (OLAP) — the same data stored column-by-column, in fixed-size blocks. The same
  aggregate reads only the `region` and `amount` columns, and **skips whole blocks** whose region
  set doesn't contain the target (a zone-map / data-skipping). `cellsRead` is dramatically lower.
- **`LambdaView`** — an append-only event log with a **batch layer** (recompute the accurate
  aggregate over the whole log) and a **speed layer** (incremental aggregate over events since the
  last batch). `servingView` merges the two; re-running the batch folds the speed layer back in.
- **`AggResult`** — `(sum, cellsRead)` so the row-vs-column cost is visible.

Written in the Streams style (`groupingBy`, `summingLong`, `flatMapToInt`, `filter`) with no
comments; the block iteration uses `IntStream.iterate`.

## Run

```
mvn -q -o compile
java -cp data-intensive/target/classes com.codivora.education.hld.dataintensive.DataIntensiveDemo
```

## What the demo shows

- **A** OLTP point get; **B** the same aggregate on a row store vs a column store, with the
  `cellsRead` gap and block skipping; **C** the Lambda batch+speed serving view and its reconciliation.
