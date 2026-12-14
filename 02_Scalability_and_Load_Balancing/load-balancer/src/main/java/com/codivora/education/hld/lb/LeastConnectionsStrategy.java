package com.codivora.education.hld.lb;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class LeastConnectionsStrategy implements LoadBalancingStrategy {

  private final Map<String, Integer> activeLoad = new LinkedHashMap<>();

  LeastConnectionsStrategy(List<Server> servers) {
    if (servers.isEmpty()) throw new IllegalArgumentException("servers required");
    servers.forEach(server -> activeLoad.put(server.id(), 0));
  }

  @Override
  public String name() {
    return "least-connections";
  }

  @Override
  public String route(Request request) {
    String chosen =
        activeLoad.entrySet().stream()
            .min(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElseThrow();
    activeLoad.merge(chosen, request.cost(), Integer::sum);
    return chosen;
  }
}
