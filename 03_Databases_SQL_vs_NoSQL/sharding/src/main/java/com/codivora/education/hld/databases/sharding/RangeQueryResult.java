package com.codivora.education.hld.databases.sharding;

record RangeQueryResult(int matchedRows, int shardsTouched, int shardCount) {

  boolean scatterGather() {
    return shardsTouched > 1;
  }
}
