package com.codivora.education.hld.caching;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

final class Cache {

  private final int capacity;
  private final EvictionPolicy policy;
  private final Map<String, String> data = new HashMap<>();
  private long hits;
  private long misses;

  Cache(int capacity, EvictionPolicy policy) {
    if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
    this.capacity = capacity;
    this.policy = policy;
  }

  Optional<String> get(String key) {
    if (data.containsKey(key)) {
      policy.recordAccess(key);
      hits++;
      return Optional.of(data.get(key));
    }
    misses++;
    return Optional.empty();
  }

  Optional<String> put(String key, String value) {
    boolean existing = data.containsKey(key);
    Optional<String> evicted = Optional.empty();
    if (!existing && data.size() >= capacity) {
      String candidate = policy.evictCandidate();
      data.remove(candidate);
      policy.remove(candidate);
      evicted = Optional.of(candidate);
    }
    data.put(key, value);
    if (existing) {
      policy.recordAccess(key);
    } else {
      policy.recordInsert(key);
    }
    return evicted;
  }

  void delete(String key) {
    if (data.remove(key) != null) {
      policy.remove(key);
    }
  }

  boolean contains(String key) {
    return data.containsKey(key);
  }

  TreeSet<String> keys() {
    return new TreeSet<>(data.keySet());
  }

  long hits() {
    return hits;
  }

  long misses() {
    return misses;
  }

  double hitRatio() {
    long total = hits + misses;
    return total == 0 ? 0 : (double) hits / total;
  }

  String policyName() {
    return policy.name();
  }
}
