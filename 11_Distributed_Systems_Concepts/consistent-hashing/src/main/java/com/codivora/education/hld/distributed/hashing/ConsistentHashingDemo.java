package com.codivora.education.hld.distributed.hashing;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class ConsistentHashingDemo {
  private static final int KEYS = 10_000;

  private ConsistentHashingDemo() {}

  public static void main(String[] args) {
    List<String> keys = generateKeys();
    moduloCatastrophe(keys);
    ringBoundedMovement(keys);
    nodeJoin(keys);
    vnodeLoadBalance(keys);
    failureSpread(keys);
    capacityWeighting(keys);
  }

  private static void moduloCatastrophe(List<String> keys) {
    section("1. hash % N: removing one of 4 nodes remaps almost everything");
    List<String> four = new ArrayList<>(List.of("nodeA", "nodeB", "nodeC", "nodeD"));
    Map<String, String> before = placeModulo(keys, four);
    List<String> three = new ArrayList<>(List.of("nodeA", "nodeB", "nodeC"));
    Map<String, String> after = placeModulo(keys, three);
    print(
        String.format(
            "keys remapped after one node leaves = %.1f%% (every cache goes cold)",
            percentMoved(before, after)));
  }

  private static void ringBoundedMovement(List<String> keys) {
    section("2. Consistent hashing ring: only the dead node's ~1/N arc moves");
    HashRing ring = ringWith(List.of("nodeA", "nodeB", "nodeC", "nodeD"), 150);
    Map<String, String> before = placeRing(keys, ring);
    ring.removeNode("nodeD");
    Map<String, String> after = placeRing(keys, ring);
    print(
        String.format(
            "keys remapped after nodeD leaves = %.1f%% (~1/N, the rest stay put)",
            percentMoved(before, after)));
  }

  private static void nodeJoin(List<String> keys) {
    section("3. Node join: a new node steals ~1/N from its neighbors only");
    HashRing ring = ringWith(List.of("nodeA", "nodeB", "nodeC", "nodeD"), 150);
    Map<String, String> before = placeRing(keys, ring);
    ring.addNode("nodeE", 150);
    Map<String, String> after = placeRing(keys, ring);
    print(
        String.format(
            "keys remapped after nodeE joins = %.1f%% (~1/(N+1))", percentMoved(before, after)));
  }

  private static void vnodeLoadBalance(List<String> keys) {
    section("4. Virtual nodes smooth the load: many small arcs beat one lumpy arc");
    HashRing lumpy = ringWith(List.of("nodeA", "nodeB", "nodeC", "nodeD"), 1);
    HashRing smooth = ringWith(List.of("nodeA", "nodeB", "nodeC", "nodeD"), 150);
    print("vnodes=1   -> load spread " + spreadReport(load(keys, lumpy)));
    print("vnodes=150 -> load spread " + spreadReport(load(keys, smooth)));
  }

  private static void failureSpread(List<String> keys) {
    section("5. Failure inheritance: a dead node's load spreads across MANY survivors");
    HashRing lumpy = ringWith(List.of("nodeA", "nodeB", "nodeC", "nodeD"), 1);
    print(
        "vnodes=1   -> nodeD's keys land on "
            + inheritors(keys, lumpy, "nodeD")
            + " survivor(s) (one victim absorbs it all)");
    HashRing smooth = ringWith(List.of("nodeA", "nodeB", "nodeC", "nodeD"), 150);
    print(
        "vnodes=150 -> nodeD's keys land on "
            + inheritors(keys, smooth, "nodeD")
            + " survivor(s) (evenly reabsorbed)");
  }

  private static void capacityWeighting(List<String> keys) {
    section("6. Capacity weighting: a bigger machine gets proportionally more vnodes");
    HashRing ring = new HashRing();
    ring.addNode("small-1", 50);
    ring.addNode("small-2", 50);
    ring.addNode("big-1", 200);
    Map<String, Integer> load = load(keys, ring);
    load.forEach(
        (node, count) ->
            print(String.format("%-8s -> %5.1f%% of keys", node, 100.0 * count / KEYS)));
    print("big-1 has 4x the vnodes, so it carries roughly 4x the keys");
  }

  private static List<String> generateKeys() {
    return IntStream.range(0, KEYS).mapToObj(i -> "user:" + i).collect(Collectors.toList());
  }

  private static HashRing ringWith(List<String> nodes, int vnodes) {
    HashRing ring = new HashRing();
    nodes.forEach(node -> ring.addNode(node, vnodes));
    return ring;
  }

  private static Map<String, String> placeModulo(List<String> keys, List<String> nodes) {
    return keys.stream()
        .collect(
            Collectors.toMap(
                key -> key,
                key ->
                    nodes.get((int) Long.remainderUnsigned(HashRing.hash(key), nodes.size())),
                (first, second) -> second,
                LinkedHashMap::new));
  }

  private static Map<String, String> placeRing(List<String> keys, HashRing ring) {
    return keys.stream()
        .collect(
            Collectors.toMap(
                key -> key, ring::route, (first, second) -> second, LinkedHashMap::new));
  }

  private static Map<String, Integer> load(List<String> keys, HashRing ring) {
    return keys.stream()
        .collect(Collectors.groupingBy(ring::route, TreeMap::new, Collectors.summingInt(key -> 1)));
  }

  private static long inheritors(List<String> keys, HashRing ring, String leaving) {
    Map<String, String> before = placeRing(keys, ring);
    ring.removeNode(leaving);
    Map<String, String> after = placeRing(keys, ring);
    return keys.stream()
        .filter(key -> before.get(key).equals(leaving))
        .map(after::get)
        .distinct()
        .count();
  }

  private static double percentMoved(Map<String, String> before, Map<String, String> after) {
    long moved =
        before.keySet().stream().filter(key -> !before.get(key).equals(after.get(key))).count();
    return 100.0 * moved / before.size();
  }

  private static String spreadReport(Map<String, Integer> load) {
    int min = load.values().stream().mapToInt(Integer::intValue).min().orElse(0);
    int max = load.values().stream().mapToInt(Integer::intValue).max().orElse(0);
    double ratio = min == 0 ? Double.POSITIVE_INFINITY : (double) max / min;
    return String.format("%s  (max/min = %.2f)", load, ratio);
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
