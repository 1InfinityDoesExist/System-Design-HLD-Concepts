package com.codivora.education.hld.reliability;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

public final class CircuitBreaker {
  public enum State {
    CLOSED,
    OPEN,
    HALF_OPEN
  }

  private final int failureThreshold;
  private final long cooldownMillis;
  private final LongSupplier clock;
  private State state = State.CLOSED;
  private int consecutiveFailures;
  private long openedAt;
  private boolean trialTaken;
  private final Map<State, BooleanSupplier> admission = new EnumMap<>(State.class);

  public CircuitBreaker(int failureThreshold, long cooldownMillis, LongSupplier clock) {
    if (failureThreshold < 1 || cooldownMillis < 1) {
      throw new IllegalArgumentException("threshold and cooldown must be positive");
    }
    this.failureThreshold = failureThreshold;
    this.cooldownMillis = cooldownMillis;
    this.clock = clock;
    admission.put(State.CLOSED, () -> true);
    admission.put(State.OPEN, () -> false);
    admission.put(State.HALF_OPEN, this::takeTrial);
  }

  public boolean allowRequest() {
    if (state == State.OPEN && clock.getAsLong() - openedAt >= cooldownMillis) {
      state = State.HALF_OPEN;
      trialTaken = false;
    }
    return admission.get(state).getAsBoolean();
  }

  public void onSuccess() {
    if (state == State.HALF_OPEN) {
      state = State.CLOSED;
    }
    consecutiveFailures = 0;
  }

  public void onFailure() {
    if (state == State.HALF_OPEN) {
      trip();
      return;
    }
    consecutiveFailures++;
    if (consecutiveFailures >= failureThreshold) {
      trip();
    }
  }

  public State state() {
    return state;
  }

  private boolean takeTrial() {
    if (trialTaken) {
      return false;
    }
    trialTaken = true;
    return true;
  }

  private void trip() {
    state = State.OPEN;
    openedAt = clock.getAsLong();
    consecutiveFailures = 0;
    trialTaken = false;
  }
}
