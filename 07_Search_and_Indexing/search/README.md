# Search and Indexing — Inverted Index

A runnable demo of the data structure behind every search engine: the **inverted index**.

## What the code does

- **`Document`** — an `(id, text)` record; the corpus is a list of these.
- **`Posting`** — `(docId, termFrequency, positions)`; one entry per document that contains a term.
- **`InvertedIndex`** — the core. `add(doc)` tokenizes the text (lowercase, split on non-alphanumeric)
  and, for every term, records a `Posting` with the term frequency and the list of positions. The
  index maps `term -> postings`, which is what makes lookups O(1) on the term instead of scanning
  every document.
  - `postings(term)` — the raw postings list for a term.
  - `booleanAnd(...)` / `booleanOr(...)` — intersect / union the matching document sets.
  - `phrase("quick brown")` — a position-aware query: a document matches only if the terms appear at
    consecutive positions (uses the `positions` in each posting).
  - `search(query)` — ranks matching documents by **TF-IDF** (`tf * log(N / df)`), so rarer terms
    weigh more and documents that use a term more often rank higher.
  - `autocomplete(prefix)` — prefix search over the term dictionary (the connection to a trie).
- **`RankedResult`** — a `(docId, score)` record returned by `search`.

The implementation is written in the Streams style (`groupingBy`, `flatMap`, `reduce`, `anyMatch`,
`sorted`) with no comments.

## Run

```
mvn -q -o compile
java -cp search/target/classes com.codivora.education.hld.search.SearchDemo
```

## What the demo shows

- **A** postings for `quick`; **B** boolean AND; **C** boolean OR; **D** phrase query via positions;
- **E** TF-IDF ranked search; **F** prefix autocomplete over the term dictionary.
