package com.codivora.education.hld.broker;

import java.util.ArrayList;
import java.util.List;

final class Partition {

  private final String topic;
  private final int id;
  private final List<Record> log = new ArrayList<>();

  Partition(String topic, int id) {
    this.topic = topic;
    this.id = id;
  }

  Record append(String key, String value) {
    long offset = log.size();
    Record record = new Record(topic, id, offset, key, value);
    log.add(record);
    return record;
  }

  List<Record> readFrom(long offset) {
    if (offset >= log.size()) return List.of();
    return List.copyOf(log.subList((int) offset, log.size()));
  }

  long endOffset() {
    return log.size();
  }
}
