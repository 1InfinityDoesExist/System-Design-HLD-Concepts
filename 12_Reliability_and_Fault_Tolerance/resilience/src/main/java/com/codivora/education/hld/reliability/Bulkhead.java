package com.codivora.education.hld.reliability;

public final class Bulkhead {
  private final String name;
  private final int maxConcurrent;
  private int inFlight;
  private int rejected;

  public Bulkhead(String name, int maxConcurrent) {
    if (maxConcurrent < 1) {
      throw new IllegalArgumentException("pool size must be positive");
    }
    this.name = name;
    this.maxConcurrent = maxConcurrent;
  }

  public boolean tryAcquire() {
    if (inFlight >= maxConcurrent) {
      rejected++;
      return false;
    }
    inFlight++;
    return true;
  }

  public void release() {
    if (inFlight > 0) {
      inFlight--;
    }
  }

  public String name() {
    return name;
  }

  public int maxConcurrent() {
    return maxConcurrent;
  }

  public int inFlight() {
    return inFlight;
  }

  public int rejected() {
    return rejected;
  }
}
