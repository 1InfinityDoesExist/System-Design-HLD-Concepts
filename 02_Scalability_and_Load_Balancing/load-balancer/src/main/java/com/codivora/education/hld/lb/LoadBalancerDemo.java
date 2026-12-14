package com.codivora.education.hld.lb;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class LoadBalancerDemo {

  private static final List<Server> UNIFORM =
      List.of(new Server("web-1", 1), new Server("web-2", 1), new Server("web-3", 1));
  private static final List<Server> WEIGHTED =
      List.of(new Server("web-1", 1), new Server("web-2", 2), new Server("web-3", 3));

  private LoadBalancerDemo() {}

  public static void main(String[] args) {
    List<Request> requests = mixedCostRequests();

    System.out.println("=== LB STRATEGIES over 12 requests, costs [10,1,1] repeating ===");
    System.out.println("(requests are long-lived: least-connections load accumulates)");
    System.out.println();
    report(
        new RoundRobinStrategy(UNIFORM),
        requests,
        "even COUNT but the heavy requests all land on web-1 -> load skew");
    report(
        new LeastConnectionsStrategy(UNIFORM),
        requests,
        "self-corrects for variable cost -> balanced LOAD");
    report(
        new WeightedRoundRobinStrategy(WEIGHTED),
        requests,
        "count proportional to weights 1:2:3 (heterogeneous fleet)");

    stickiness();
    remapComparison();
  }

  private static List<Request> mixedCostRequests() {
    int[] costs = {10, 1, 1};
    return IntStream.range(0, 12)
        .mapToObj(i -> new Request("c" + i, costs[i % 3]))
        .collect(Collectors.toList());
  }

  private static void report(LoadBalancingStrategy strategy, List<Request> requests, String note) {
    Map<String, Integer> count = new LinkedHashMap<>();
    Map<String, Integer> load = new LinkedHashMap<>();
    for (Request request : requests) {
      String server = strategy.route(request);
      count.merge(server, 1, Integer::sum);
      load.merge(server, request.cost(), Integer::sum);
    }
    System.out.println("-- " + strategy.name() + " --");
    count
        .keySet()
        .forEach(
            server ->
                System.out.println(
                    "  " + server + ": count=" + count.get(server) + " load=" + load.get(server)));
    System.out.println("  -> " + note);
    System.out.println();
  }

  private static void stickiness() {
    System.out.println("=== CONSISTENT-HASH: same key -> same server (cache/affinity) ===");
    ConsistentHashStrategy ch = new ConsistentHashStrategy(UNIFORM, 200);
    List.of("user:alice", "user:bob", "user:carol")
        .forEach(
            key -> {
              String first = ch.route(new Request(key, 1));
              String again = ch.route(new Request(key, 1));
              System.out.println("  " + key + " -> " + first + " (repeat -> " + again + ")");
            });
    Map<String, Integer> dist = new LinkedHashMap<>();
    IntStream.range(0, 3000)
        .forEach(i -> dist.merge(ch.route(new Request("key:" + i, 1)), 1, Integer::sum));
    System.out.println("  3000 keys spread across ring (200 vnodes/node): " + dist);
    System.out.println();
  }

  private static void remapComparison() {
    System.out.println("=== MOD-N vs RING: keys remapped when adding web-4 (3 -> 4 nodes) ===");
    List<String> keys =
        IntStream.range(0, 10_000).mapToObj(i -> "user:" + i).collect(Collectors.toList());

    List<String> before = List.of("web-1", "web-2", "web-3");
    List<String> after = List.of("web-1", "web-2", "web-3", "web-4");
    int modMoved = modNMoved(keys, before, after);
    System.out.println(
        "  mod-N   : "
            + pct(modMoved, keys.size())
            + " of keys remapped"
            + "  (cache wiped -> DB stampede)");

    HashRing ringBefore = new HashRing(200);
    before.forEach(ringBefore::addNode);
    HashRing ringAfter = new HashRing(200);
    after.forEach(ringAfter::addNode);
    int ringMoved =
        (int)
            keys.stream()
                .filter(key -> !ringBefore.route(key).equals(ringAfter.route(key)))
                .count();
    System.out.println(
        "  ring    : "
            + pct(ringMoved, keys.size())
            + " of keys remapped"
            + "  (~1/N = ~25%, only the new node's arc moves)");
  }

  private static int modNMoved(List<String> keys, List<String> before, List<String> after) {
    return (int)
        keys.stream()
            .filter(
                key ->
                    !before
                        .get((int) (HashRing.hash(key) % before.size()))
                        .equals(after.get((int) (HashRing.hash(key) % after.size()))))
            .count();
  }

  private static String pct(int part, int total) {
    return String.format("%.1f%%", 100.0 * part / total);
  }
}
