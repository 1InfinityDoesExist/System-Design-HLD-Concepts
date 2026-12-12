package com.codivora.education.hld.distributed.clocks;

import java.util.List;
import java.util.TreeMap;

public final class VectorClock {
  private final List<String> nodes;
  private final TreeMap<String, Integer> slots = new TreeMap<>();

  public VectorClock(List<String> nodes) {
    this.nodes = List.copyOf(nodes);
    nodes.forEach(node -> slots.put(node, 0));
  }

  private VectorClock(List<String> nodes, TreeMap<String, Integer> slots) {
    this.nodes = nodes;
    this.slots.putAll(slots);
  }

  public VectorClock copy() {
    return new VectorClock(nodes, slots);
  }

  public void tick(String node) {
    slots.merge(node, 1, Integer::sum);
  }

  public void mergeFrom(VectorClock incoming, String receiver) {
    for (String node : nodes) {
      slots.put(node, Math.max(slots.get(node), incoming.slots.get(node)));
    }
    tick(receiver);
  }

  public Ordering compareTo(VectorClock other) {
    boolean anyLess = false;
    boolean anyGreater = false;
    for (String node : nodes) {
      int mine = slots.get(node);
      int theirs = other.slots.get(node);
      if (mine < theirs) {
        anyLess = true;
      } else if (mine > theirs) {
        anyGreater = true;
      }
    }
    if (anyLess && anyGreater) {
      return Ordering.CONCURRENT;
    }
    if (anyLess) {
      return Ordering.BEFORE;
    }
    if (anyGreater) {
      return Ordering.AFTER;
    }
    return Ordering.EQUAL;
  }

  @Override
  public String toString() {
    return slots.values().toString();
  }
}
