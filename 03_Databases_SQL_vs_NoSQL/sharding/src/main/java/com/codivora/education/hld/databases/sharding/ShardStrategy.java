package com.codivora.education.hld.databases.sharding;

interface ShardStrategy {

  String name();

  int shardFor(long key);
}
