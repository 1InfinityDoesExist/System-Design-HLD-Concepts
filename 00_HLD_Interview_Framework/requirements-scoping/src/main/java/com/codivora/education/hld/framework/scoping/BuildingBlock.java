package com.codivora.education.hld.framework.scoping;

enum BuildingBlock {
  LOAD_BALANCER("Load balancer", "you have more than one server"),
  CACHE("Cache", "the same data is read far more than written, or a few keys are hot"),
  CDN("CDN", "static files or media are served to far-away users"),
  QUEUE("Queue", "work can be deferred, must survive spikes, or producers need decoupling"),
  DATABASE("Database", "you need a durable source of truth"),
  READ_REPLICA("Read replica", "reads outgrow one node, or you need a hot standby"),
  SHARD("Shard", "data volume or write throughput exceeds one node");

  private final String label;
  private final String trigger;

  BuildingBlock(String label, String trigger) {
    this.label = label;
    this.trigger = trigger;
  }

  String label() {
    return label;
  }

  String trigger() {
    return trigger;
  }
}
