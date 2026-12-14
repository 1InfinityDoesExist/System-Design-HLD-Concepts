package com.codivora.education.hld.distributed.hashing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.IntStream;

public final class HashRing {
  private final TreeMap<Long, String> ring = new TreeMap<>();
  private final Map<String, Integer> vnodeCounts = new TreeMap<>();

  public void addNode(String node, int vnodes) {
    if (vnodes < 1) {
      throw new IllegalArgumentException("vnodes must be positive");
    }
    vnodeCounts.put(node, vnodes);
    IntStream.range(0, vnodes).forEach(i -> ring.put(hash(node + "#" + i), node));
  }

  public void removeNode(String node) {
    int vnodes = vnodeCounts.getOrDefault(node, 0);
    IntStream.range(0, vnodes).forEach(i -> ring.remove(hash(node + "#" + i)));
    vnodeCounts.remove(node);
  }

  public String route(String key) {
    if (ring.isEmpty()) {
      throw new IllegalStateException("no nodes on the ring");
    }
    long point = hash(key);
    SortedMap<Long, String> tail = ring.tailMap(point);
    Long owner = tail.isEmpty() ? ring.firstKey() : tail.firstKey();
    return ring.get(owner);
  }

  public int vnodeCount() {
    return ring.size();
  }

  public static long hash(String value) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-1");
      byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
      long result = 0;
      for (int i = 0; i < 8; i++) {
        result = (result << 8) | (digest[i] & 0xff);
      }
      return result;
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-1 unavailable", e);
    }
  }
}
