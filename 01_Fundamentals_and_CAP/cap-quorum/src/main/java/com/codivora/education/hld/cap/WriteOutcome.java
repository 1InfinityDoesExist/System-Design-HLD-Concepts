package com.codivora.education.hld.cap;

record WriteOutcome(boolean success, boolean refused, long version, int acks, int required) {

  static WriteOutcome ok(long version, int acks, int required) {
    return new WriteOutcome(true, false, version, acks, required);
  }

  static WriteOutcome refused(int acks, int required) {
    return new WriteOutcome(false, true, 0, acks, required);
  }
}
