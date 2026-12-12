# vector-clocks — logical time, causal vs concurrent

Plain-Java demo of chapter 11's clocks section.

## Demonstrates
1. Wall clocks lie: a larger timestamp does not prove a later event.
2. Lamport clocks give a consistent order but cannot detect concurrency.
3. Vector clocks detect BEFORE / AFTER / CONCURRENT from the vectors.
4. Dynamo cart: concurrent writes merge as siblings (nothing lost) where
   last-write-wins silently drops an item.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.distributed.clocks.VectorClockDemo
```
