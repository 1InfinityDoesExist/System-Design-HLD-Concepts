package com.codivora.education.hld.observability;

public final class Counter {
  private final String name;
  private long value;

  public Counter(String name) {
    this.name = name;
  }

  public void inc() {
    inc(1);
  }

  public void inc(long delta) {
    if (delta < 0) {
      throw new IllegalArgumentException("a counter only ever increases");
    }
    value += delta;
  }

  public long value() {
    return value;
  }

  public void resetToZero() {
    value = 0;
  }

  public String name() {
    return name;
  }
}
