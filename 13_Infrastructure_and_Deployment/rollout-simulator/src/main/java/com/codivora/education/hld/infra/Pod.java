package com.codivora.education.hld.infra;

public final class Pod {
  public enum Phase {
    STARTING,
    READY,
    CRASHED
  }

  private final int id;
  private final AppVersion version;
  private final int warmupTicks;
  private int ticksRemaining;
  private boolean crashed;

  public Pod(int id, AppVersion version, int warmupTicks) {
    this.id = id;
    this.version = version;
    this.warmupTicks = warmupTicks;
    this.ticksRemaining = warmupTicks;
  }

  public void tick() {
    if (!crashed && ticksRemaining > 0) {
      ticksRemaining--;
    }
  }

  public boolean livenessPasses() {
    return !crashed;
  }

  public boolean readinessPasses() {
    return !crashed && ticksRemaining == 0;
  }

  public Phase phase() {
    if (crashed) {
      return Phase.CRASHED;
    }
    return ticksRemaining == 0 ? Phase.READY : Phase.STARTING;
  }

  public void crash() {
    crashed = true;
  }

  public void restart() {
    crashed = false;
    ticksRemaining = warmupTicks;
  }

  public int id() {
    return id;
  }

  public AppVersion version() {
    return version;
  }
}
