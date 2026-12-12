package com.codivora.education.hld.lb;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class LeastConnectionsStrategy implements LoadBalancingStrategy {

  private final Map<String, Integer> activeLoad = new LinkedHashMap<>();

  LeastConnectionsStrategy(List<Server> servers) {
    if (servers.isEmpty()) throw new IllegalArgumentException("servers required");
    for (Server server : servers) activeLoad.put(server.id(), 0);
  }

  @Override
  public String name() {
    return "least-connections";
  }

  @Override
  public String route(Request request) {
    String chosen = null;
    int min = Integer.MAX_VALUE;
    for (Map.Entry<String, Integer> entry : activeLoad.entrySet()) {
      if (entry.getValue() < min) {
        min = entry.getValue();
        chosen = entry.getKey();
      }
    }
    activeLoad.merge(chosen, request.cost(), Integer::sum);
    return chosen;
  }
}
