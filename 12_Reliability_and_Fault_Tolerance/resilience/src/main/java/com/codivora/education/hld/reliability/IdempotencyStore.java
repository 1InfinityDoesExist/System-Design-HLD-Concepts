package com.codivora.education.hld.reliability;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class IdempotencyStore {
  private final Map<String, String> results = new HashMap<>();
  private int executions;

  public String execute(String key, Supplier<String> sideEffect) {
    if (results.containsKey(key)) {
      return results.get(key);
    }
    executions++;
    String result = sideEffect.get();
    results.put(key, result);
    return result;
  }

  public int executions() {
    return executions;
  }
}
