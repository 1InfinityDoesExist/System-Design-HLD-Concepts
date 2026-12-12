package com.codivora.education.hld.caching;

final class WriteThrough implements CacheStore {

  private final Cache cache;
  private final Database db;

  WriteThrough(Cache cache, Database db) {
    this.cache = cache;
    this.db = db;
  }

  @Override
  public String name() {
    return "write-through";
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
    db.write(key, value);
  }
}
