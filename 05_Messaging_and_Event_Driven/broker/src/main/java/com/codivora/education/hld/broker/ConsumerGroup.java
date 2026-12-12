package com.codivora.education.hld.broker;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ConsumerGroup {

  private final String groupId;
  private final Topic topic;
  private final Map<Integer, Long> committed = new HashMap<>();

  ConsumerGroup(String groupId, Topic topic) {
    this.groupId = groupId;
    this.topic = topic;
  }

  String groupId() {
    return groupId;
  }

  long committedOffset(int partition) {
    return committed.getOrDefault(partition, 0L);
  }

  List<Record> poll(int partition) {
    return topic.read(partition, committedOffset(partition));
  }

  void commit(int partition, long nextOffset) {
    committed.put(partition, nextOffset);
  }

  long lag(int partition) {
    return topic.endOffset(partition) - committedOffset(partition);
  }
}
