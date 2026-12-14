package com.codivora.education.hld.distributed.consensus;

import java.util.Arrays;
import java.util.List;

public final class ReplicaSet {
  public record VersionedValue(String value, int version) {}

  private final VersionedValue[] store;

  public ReplicaSet(int n, String initialValue) {
    if (n < 1) {
      throw new IllegalArgumentException("need at least one replica");
    }
    this.store = new VersionedValue[n];
    Arrays.setAll(store, i -> new VersionedValue(initialValue, 1));
  }

  public void write(List<Integer> targets, String value, int version) {
    targets.forEach(index -> store[index] = new VersionedValue(value, version));
  }

  public VersionedValue read(List<Integer> from) {
    return from.stream()
        .map(index -> store[index])
        .reduce((newest, candidate) -> candidate.version() > newest.version() ? candidate : newest)
        .orElseThrow(() -> new IllegalArgumentException("read set must not be empty"));
  }

  public int size() {
    return store.length;
  }
}
