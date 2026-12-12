package com.codivora.education.hld.framework.scoping;

enum Symptom {
  MULTIPLE_SERVERS("more than one app server", BuildingBlock.LOAD_BALANCER),
  READS_DOMINATE("reads far outnumber writes", BuildingBlock.CACHE),
  HOT_KEYS("a few keys are read very hot", BuildingBlock.CACHE),
  STATIC_MEDIA_GLOBAL("static media served worldwide", BuildingBlock.CDN),
  DEFERRABLE_WORK("work that can be done later", BuildingBlock.QUEUE),
  SPIKY_TRAFFIC("bursty, spiky traffic to absorb", BuildingBlock.QUEUE),
  DURABLE_TRUTH("a durable source of truth is needed", BuildingBlock.DATABASE),
  READS_OUTGROW_NODE("read throughput outgrows one DB node", BuildingBlock.READ_REPLICA),
  DATA_EXCEEDS_NODE("data volume exceeds one node", BuildingBlock.SHARD),
  WRITES_EXCEED_NODE("write throughput exceeds one node", BuildingBlock.SHARD);

  private final String description;
  private final BuildingBlock block;

  Symptom(String description, BuildingBlock block) {
    this.description = description;
    this.block = block;
  }

  String description() {
    return description;
  }

  BuildingBlock block() {
    return block;
  }
}
