package com.codivora.education.hld.distributed.clocks;

public final class LamportClock {
  private long counter;

  public long tick() {
    return ++counter;
  }

  public long onReceive(long incoming) {
    counter = Math.max(counter, incoming) + 1;
    return counter;
  }

  public long value() {
    return counter;
  }
}
