# Search and Indexing — Spring Boot Examples

The core mechanism of search systems, demonstrated as a runnable inverted-index engine.

## Modules

- `search` — an **inverted index** (`term -> postings`) with tokenization, boolean AND/OR, a
  position-aware phrase query, TF-IDF ranking, and prefix autocomplete (the trie connection). Plain
  Java, Streams style, with a `main()` demo.

## Build

```
mvn -q -o compile
```

Then run the demo:

```
cd search
java -cp target/classes com.codivora.education.hld.search.SearchDemo
```
