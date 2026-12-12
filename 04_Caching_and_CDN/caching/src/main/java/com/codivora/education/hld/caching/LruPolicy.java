package com.codivora.education.hld.caching;

import java.util.LinkedHashMap;
import java.util.Map;

final class LruPolicy implements EvictionPolicy {

  private final Map<String, Boolean> order = new LinkedHashMap<>(16, 0.75f, true);

  @Override
  public String name() {
    return "LRU";
  }

  @Override
  public void recordInsert(String key) {
    order.put(key, Boolean.TRUE);
  }

  @Override
  public void recordAccess(String key) {
    order.get(key);
  }

  @Override
  public void remove(String key) {
    order.remove(key);
  }

  @Override
  public String evictCandidate() {
    return order.keySet().iterator().next();
  }
}
