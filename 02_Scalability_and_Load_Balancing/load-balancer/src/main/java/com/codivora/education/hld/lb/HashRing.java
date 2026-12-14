package com.codivora.education.hld.lb;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

final class HashRing {

  private final TreeMap<Long, String> ring = new TreeMap<>();
  private final int virtualNodes;

  HashRing(int virtualNodes) {
    if (virtualNodes <= 0) throw new IllegalArgumentException("virtualNodes must be positive");
    this.virtualNodes = virtualNodes;
  }

  void addNode(String serverId) {
    IntStream.range(0, virtualNodes).forEach(i -> ring.put(hash(serverId + "#vn" + i), serverId));
  }

  void removeNode(String serverId) {
    IntStream.range(0, virtualNodes).forEach(i -> ring.remove(hash(serverId + "#vn" + i)));
  }

  String route(String key) {
    if (ring.isEmpty()) throw new IllegalStateException("ring is empty");
    long h = hash(key);
    Map.Entry<Long, String> entry = ring.ceilingEntry(h);
    if (entry == null) entry = ring.firstEntry();
    return entry.getValue();
  }

  static long hash(String input) {
    long h = 0xcbf29ce484222325L;
    for (byte b : input.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
      h ^= (b & 0xff);
      h *= 0x100000001b3L;
    }
    h ^= (h >>> 33);
    h *= 0xff51afd7ed558ccdL;
    h ^= (h >>> 33);
    h *= 0xc4ceb9fe1a85ec53L;
    h ^= (h >>> 33);
    return h & 0x7fffffffffffffffL;
  }
}
