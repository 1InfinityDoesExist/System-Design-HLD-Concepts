package com.codivora.education.hld.caching;

import java.util.LinkedHashSet;
import java.util.Set;

final class WriteBack implements CacheStore {

  private final Cache cache;
  private final Database db;
  private final Set<String> dirty = new LinkedHashSet<>();

  WriteBack(Cache cache, Database db) {
    this.cache = cache;
    this.db = db;
  }

  @Override
  public String name() {
    return "write-back";
  }

  @Override
  public String read(String key) {
    return cache
        .get(key)
        .orElseGet(
            () -> {
              String value = db.read(key);
              cache.put(key, value);
              return value;
            });
  }

  @Override
  public void write(String key, String value) {
    cache.put(key, value);
    dirty.add(key);
  }

  int pendingFlush() {
    return dirty.size();
  }

  void flush() {
    for (String key : dirty) {
      cache.get(key).ifPresent(value -> db.write(key, value));
    }
    dirty.clear();
  }

  void crash() {
    dirty.clear();
  }
}
