package com.codivora.education.hld.broker;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

final class Topic {

  private final String name;
  private final int partitionCount;
  private final List<Partition> partitions = new ArrayList<>();

  Topic(String name, int partitionCount) {
    if (partitionCount <= 0) throw new IllegalArgumentException("partitionCount must be positive");
    this.name = name;
    this.partitionCount = partitionCount;
    IntStream.range(0, partitionCount).forEach(i -> partitions.add(new Partition(name, i)));
  }

  int partitionFor(String key) {
    long h = 0xcbf29ce484222325L;
    for (byte b : key.getBytes(StandardCharsets.UTF_8)) {
      h ^= (b & 0xff);
      h *= 0x100000001b3L;
    }
    return (int) Math.floorMod(h, partitionCount);
  }

  Record append(String key, String value) {
    return partitions.get(partitionFor(key)).append(key, value);
  }

  List<Record> read(int partition, long fromOffset) {
    return partitions.get(partition).readFrom(fromOffset);
  }

  long endOffset(int partition) {
    return partitions.get(partition).endOffset();
  }

  int partitionCount() {
    return partitionCount;
  }

  String name() {
    return name;
  }
}
