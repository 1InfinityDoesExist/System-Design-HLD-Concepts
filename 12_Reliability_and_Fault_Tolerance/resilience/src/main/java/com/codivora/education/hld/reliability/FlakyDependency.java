package com.codivora.education.hld.reliability;

public final class FlakyDependency {
  private final long recoversAtMillis;

  public FlakyDependency(long recoversAtMillis) {
    this.recoversAtMillis = recoversAtMillis;
  }

  public boolean callSucceeds(long nowMillis) {
    return nowMillis >= recoversAtMillis;
  }
}
