package com.codivora.education.hld.caching;

interface EvictionPolicy {

  String name();

  void recordInsert(String key);

  void recordAccess(String key);

  void remove(String key);

  String evictCandidate();
}
