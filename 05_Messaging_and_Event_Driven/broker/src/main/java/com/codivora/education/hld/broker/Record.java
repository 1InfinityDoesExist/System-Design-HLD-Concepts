package com.codivora.education.hld.broker;

record Record(String topic, int partition, long offset, String key, String value) {

  String messageId() {
    return topic + "-" + partition + "-" + offset;
  }
}
