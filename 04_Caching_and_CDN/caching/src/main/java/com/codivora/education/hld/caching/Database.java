package com.codivora.education.hld.caching;

import java.util.HashMap;
import java.util.Map;

final class Database {

  private final Map<String, String> store = new HashMap<>();
  private long reads;
  private long writes;

  String read(String key) {
    reads++;
    return store.getOrDefault(key, "(none)");
  }

  void write(String key, String value) {
    writes++;
    store.put(key, value);
  }

  void seed(String key, String value) {
    store.put(key, value);
  }

  String peek(String key) {
    return store.getOrDefault(key, "(none)");
  }

  long reads() {
    return reads;
  }

  long writes() {
    return writes;
  }
}
