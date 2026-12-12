package com.codivora.education.hld.caching;

import java.util.LinkedHashMap;
import java.util.Map;

final class LfuPolicy implements EvictionPolicy {

  private final Map<String, Integer> frequency = new LinkedHashMap<>();

  @Override
  public String name() {
    return "LFU";
  }

  @Override
  public void recordInsert(String key) {
    frequency.put(key, 1);
  }

  @Override
  public void recordAccess(String key) {
    frequency.merge(key, 1, Integer::sum);
  }

  @Override
  public void remove(String key) {
    frequency.remove(key);
  }

  @Override
  public String evictCandidate() {
    String candidate = null;
    int min = Integer.MAX_VALUE;
    for (Map.Entry<String, Integer> entry : frequency.entrySet()) {
      if (entry.getValue() < min) {
        min = entry.getValue();
        candidate = entry.getKey();
      }
    }
    return candidate;
  }
}
