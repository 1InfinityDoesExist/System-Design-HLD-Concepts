package com.codivora.education.hld.lb;

import java.util.List;

final class ConsistentHashStrategy implements LoadBalancingStrategy {

  private final HashRing ring;

  ConsistentHashStrategy(List<Server> servers, int virtualNodes) {
    if (servers.isEmpty()) throw new IllegalArgumentException("servers required");
    this.ring = new HashRing(virtualNodes);
    for (Server server : servers) ring.addNode(server.id());
  }

  @Override
  public String name() {
    return "consistent-hash";
  }

  @Override
  public String route(Request request) {
    return ring.route(request.clientKey());
  }
}
