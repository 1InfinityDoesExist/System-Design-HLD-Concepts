package com.codivora.education.hld.lb;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

final class WeightedRoundRobinStrategy implements LoadBalancingStrategy {

  private final List<String> expanded = new ArrayList<>();
  private int next;

  WeightedRoundRobinStrategy(List<Server> servers) {
    if (servers.isEmpty()) throw new IllegalArgumentException("servers required");
    servers.stream()
        .flatMap(server -> IntStream.range(0, server.weight()).mapToObj(i -> server.id()))
        .forEach(expanded::add);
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
