package com.codivora.education.hld.search;

import java.util.List;

public final class SearchDemo {
  private SearchDemo() {}

  public static void main(String[] args) {
    InvertedIndex index = new InvertedIndex();
    List.of(
            new Document(1, "the quick brown fox jumps over the lazy dog"),
            new Document(2, "a quick brown dog outpaces a quick fox"),
            new Document(3, "search engines build an inverted index for fast retrieval"),
            new Document(4, "an inverted index maps each term to a postings list"),
            new Document(5, "the lazy dog sleeps while the quick fox runs"))
        .forEach(index::add);

    System.out.println("=== A. postings list for 'quick' (docId, tf, positions) ===");
    index
        .postings("quick")
        .forEach(
            posting ->
                System.out.println(
                    "  doc "
                        + posting.docId()
                        + " tf="
                        + posting.termFrequency()
                        + " positions="
                        + posting.positions()));

    System.out.println("\n=== B. boolean AND: quick AND fox ===");
    System.out.println("  docs = " + index.booleanAnd("quick", "fox"));

    System.out.println("\n=== C. boolean OR: dog OR index ===");
    System.out.println("  docs = " + index.booleanOr("dog", "index"));

    System.out.println("\n=== D. phrase query: \"quick brown\" (position-aware) ===");
    System.out.println("  docs = " + index.phrase("quick brown"));

    System.out.println("\n=== E. ranked search (TF-IDF): 'inverted index' ===");
    index
        .search("inverted index")
        .forEach(
            result ->
                System.out.println(
                    "  doc "
                        + result.docId()
                        + String.format(" score=%.3f", result.score())
                        + "  | "
                        + index.document(result.docId()).text()));

    System.out.println(
        "\n=== F. autocomplete over the term dictionary (trie connection): prefix 'in' ===");
    System.out.println("  terms = " + index.autocomplete("in"));
  }
}
