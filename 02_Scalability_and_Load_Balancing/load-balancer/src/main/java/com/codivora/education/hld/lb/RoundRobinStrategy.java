package com.codivora.education.hld.lb;

import java.util.List;

final class RoundRobinStrategy implements LoadBalancingStrategy {

  private final List<Server> servers;
  private int next;

  RoundRobinStrategy(List<Server> servers) {
    if (servers.isEmpty()) throw new IllegalArgumentException("servers required");
    this.servers = List.copyOf(servers);
  }

  @Override
  public String name() {
    return "round-robin";
  }

  @Override
  public String route(Request request) {
    Server chosen = servers.get(next % servers.size());
    next++;
    return chosen.id();
  }
}
