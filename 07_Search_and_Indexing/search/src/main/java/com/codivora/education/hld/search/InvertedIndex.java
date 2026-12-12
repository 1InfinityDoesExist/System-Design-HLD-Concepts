package com.codivora.education.hld.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class InvertedIndex {
  private final Map<String, List<Posting>> index = new LinkedHashMap<>();
  private final Map<Integer, Document> documents = new LinkedHashMap<>();

  void add(Document doc) {
    documents.put(doc.id(), doc);
    List<String> tokens = tokenize(doc.text());
    Map<String, List<Integer>> positionsByTerm =
        IntStream.range(0, tokens.size())
            .boxed()
            .collect(Collectors.groupingBy(tokens::get, Collectors.toList()));
    positionsByTerm.forEach(
        (term, positions) ->
            index
                .computeIfAbsent(term, key -> new ArrayList<>())
                .add(new Posting(doc.id(), positions.size(), positions)));
  }

  List<Posting> postings(String term) {
    return index.getOrDefault(term.toLowerCase(), List.of());
  }

  List<Integer> booleanAnd(String... terms) {
    return Arrays.stream(terms)
        .map(this::docIds)
        .reduce(
            (left, right) -> {
              TreeSet<Integer> intersection = new TreeSet<>(left);
              intersection.retainAll(right);
              return intersection;
            })
        .map(List::copyOf)
        .orElse(List.of());
  }

  List<Integer> booleanOr(String... terms) {
    return Arrays.stream(terms)
        .flatMap(term -> postings(term).stream())
        .map(Posting::docId)
        .distinct()
        .sorted()
        .toList();
  }

  List<Integer> phrase(String phrase) {
    List<String> terms = tokenize(phrase);
    if (terms.isEmpty()) {
      return List.of();
    }
    return booleanAnd(terms.toArray(String[]::new)).stream()
        .filter(docId -> hasConsecutive(docId, terms))
        .toList();
  }

  List<RankedResult> search(String query) {
    List<String> terms = tokenize(query);
    return booleanOr(terms.toArray(String[]::new)).stream()
        .map(docId -> new RankedResult(docId, score(docId, terms)))
        .sorted(
            Comparator.comparingDouble(RankedResult::score)
                .reversed()
                .thenComparingInt(RankedResult::docId))
        .toList();
  }

  List<String> autocomplete(String prefix) {
    String lower = prefix.toLowerCase();
    return index.keySet().stream().filter(term -> term.startsWith(lower)).sorted().toList();
  }

  Document document(int id) {
    return documents.get(id);
  }

  private double score(int docId, List<String> terms) {
    return terms.stream().mapToDouble(term -> tfIdf(docId, term)).sum();
  }

  private double tfIdf(int docId, String term) {
    int tf =
        postings(term).stream()
            .filter(posting -> posting.docId() == docId)
            .mapToInt(Posting::termFrequency)
            .findFirst()
            .orElse(0);
    if (tf == 0) {
      return 0.0;
    }
    int df = postings(term).size();
    return tf * Math.log((double) documents.size() / df);
  }

  private boolean hasConsecutive(int docId, List<String> terms) {
    return positionsIn(docId, terms.get(0)).stream()
        .anyMatch(
            start ->
                IntStream.range(1, terms.size())
                    .allMatch(
                        offset -> positionsIn(docId, terms.get(offset)).contains(start + offset)));
  }

  private List<Integer> positionsIn(int docId, String term) {
    return postings(term).stream()
        .filter(posting -> posting.docId() == docId)
        .findFirst()
        .map(Posting::positions)
        .orElse(List.of());
  }

  private Set<Integer> docIds(String term) {
    return postings(term).stream()
        .map(Posting::docId)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static List<String> tokenize(String text) {
    return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
        .filter(token -> !token.isBlank())
        .toList();
  }
}
