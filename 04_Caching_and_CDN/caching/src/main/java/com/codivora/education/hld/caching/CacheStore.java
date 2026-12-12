package com.codivora.education.hld.caching;

interface CacheStore {

  String name();

  String read(String key);

  void write(String key, String value);
}
