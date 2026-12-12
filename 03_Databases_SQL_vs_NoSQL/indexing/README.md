# indexing

Index lookup demo: hash index (O(1) point) vs sorted/range index (O(log n) point plus
range scans). `rowsExamined` makes the big-O tangible.

## Mechanism
- `IndexedTable` keeps the same rows behind a `HashMap` (hash index) and a `TreeMap`
  (sorted index, the B+tree analog with ordered keys / linked leaves).
- Point lookup: full-scan (examine n) vs hash (1) vs sorted (~log2 n).
- Range lookup: full-scan (n) vs hash (no range order -> degrades to a scan of n) vs
  sorted (`subMap`: ~log2 n descent + matched rows).

## Edge cases shown
- Hash wins point lookups but has NO native range, so a range query becomes a full scan.
- Sorted index answers ranges by descending once then walking the ordered keys.
- Write-path note: B-tree updates in place (read-optimized) vs LSM append + compaction
  (write-optimized).

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.databases.indexing.IndexingDemo
```
