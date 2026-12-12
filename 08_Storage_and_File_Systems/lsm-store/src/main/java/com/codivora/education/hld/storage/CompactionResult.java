package com.codivora.education.hld.storage;

public record CompactionResult(
    int filesBefore, int filesAfter, int entriesBefore, int entriesAfter, long rowsRewritten) {

  public int entriesReclaimed() {
    return entriesBefore - entriesAfter;
  }
}
