package com.codivora.education.hld.cap;

record ReadOutcome(
    boolean success,
    boolean refused,
    String value,
    long version,
    boolean stale,
    int replies,
    int required) {

  static ReadOutcome ok(String value, long version, boolean stale, int replies, int required) {
    return new ReadOutcome(true, false, value, version, stale, replies, required);
  }

  static ReadOutcome refused(int replies, int required) {
    return new ReadOutcome(false, true, "(refused)", 0, false, replies, required);
  }
}
