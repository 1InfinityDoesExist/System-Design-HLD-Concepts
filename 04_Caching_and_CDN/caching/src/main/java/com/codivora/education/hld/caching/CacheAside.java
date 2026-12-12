package com.codivora.education.hld.caching;

final class CacheAside implements CacheStore {

  private final Cache cache;
  private final Database db;

  CacheAside(Cache cache, Database db) {
    this.cache = cache;
    this.db = db;
  }

  @Override
  public String name() {
    return "cache-aside";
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
    db.write(key, value);
    cache.delete(key);
  }
}
