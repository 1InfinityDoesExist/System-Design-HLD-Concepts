package com.codivora.education.hld.consistency;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

final class Replica {
  private final String name;
  private final Map<String, VersionedValue> store = new HashMap<>();

  Replica(String name) {
    this.name = name;
  }

  String name() {
    return name;
  }

  void write(String key, VersionedValue value) {
    store.merge(
        key, value, (old, incoming) -> incoming.version() >= old.version() ? incoming : old);
  }

  Optional<VersionedValue> read(String key) {
    return Optional.ofNullable(store.get(key));
  }
}
