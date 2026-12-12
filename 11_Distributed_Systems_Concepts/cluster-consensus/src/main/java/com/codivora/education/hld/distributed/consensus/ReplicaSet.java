package com.codivora.education.hld.distributed.consensus;

import java.util.List;

public final class ReplicaSet {
  public record VersionedValue(String value, int version) {}

  private final VersionedValue[] store;

  public ReplicaSet(int n, String initialValue) {
    if (n < 1) {
      throw new IllegalArgumentException("need at least one replica");
    }
    this.store = new VersionedValue[n];
    for (int i = 0; i < n; i++) {
      store[i] = new VersionedValue(initialValue, 1);
    }
  }

  public void write(List<Integer> targets, String value, int version) {
    for (int index : targets) {
      store[index] = new VersionedValue(value, version);
    }
  }

  public VersionedValue read(List<Integer> from) {
    VersionedValue newest = null;
    for (int index : from) {
      VersionedValue candidate = store[index];
      if (newest == null || candidate.version() > newest.version()) {
        newest = candidate;
      }
    }
    if (newest == null) {
      throw new IllegalArgumentException("read set must not be empty");
    }
    return newest;
  }

  public int size() {
    return store.length;
  }
}
