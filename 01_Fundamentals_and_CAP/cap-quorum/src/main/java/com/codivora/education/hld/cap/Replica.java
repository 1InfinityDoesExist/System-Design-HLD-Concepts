package com.codivora.education.hld.cap;

import java.util.HashMap;
import java.util.Map;

final class Replica {

  private final int id;
  private final Map<String, VersionedValue> store = new HashMap<>();

  Replica(int id) {
    this.id = id;
  }

  int id() {
    return id;
  }

  void apply(String key, VersionedValue value) {
    VersionedValue current = store.getOrDefault(key, VersionedValue.ABSENT);
    if (value.newerThan(current)) {
      store.put(key, value);
    }
  }

  VersionedValue get(String key) {
    return store.getOrDefault(key, VersionedValue.ABSENT);
  }
}
