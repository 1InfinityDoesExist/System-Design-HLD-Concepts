package com.codivora.education.hld.lb;

import java.util.ArrayList;
import java.util.List;

final class WeightedRoundRobinStrategy implements LoadBalancingStrategy {

  private final List<String> expanded = new ArrayList<>();
  private int next;

  WeightedRoundRobinStrategy(List<Server> servers) {
    if (servers.isEmpty()) throw new IllegalArgumentException("servers required");
    for (Server server : servers) {
      for (int i = 0; i < server.weight(); i++) expanded.add(server.id());
    }
  }

  @Override
  public String name() {
    return "weighted-round-robin";
  }

  @Override
  public String route(Request request) {
    String chosen = expanded.get(next % expanded.size());
    next++;
    return chosen;
  }
}
