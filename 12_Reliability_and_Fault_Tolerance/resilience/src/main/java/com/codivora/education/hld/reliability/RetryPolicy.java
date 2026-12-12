package com.codivora.education.hld.reliability;

import java.util.Set;
import java.util.random.RandomGenerator;

public final class RetryPolicy {
  private static final Set<Integer> TRANSIENT = Set.of(429, 500, 502, 503, 504);

  private final int maxAttempts;
  private final long baseDelayMillis;
  private final long capMillis;
  private final int multiplier;

  public RetryPolicy(int maxAttempts, long baseDelayMillis, long capMillis, int multiplier) {
    if (maxAttempts < 1 || baseDelayMillis < 1 || capMillis < baseDelayMillis || multiplier < 1) {
      throw new IllegalArgumentException("invalid retry policy parameters");
    }
    this.maxAttempts = maxAttempts;
    this.baseDelayMillis = baseDelayMillis;
    this.capMillis = capMillis;
    this.multiplier = multiplier;
  }

  public boolean isRetryable(int statusCode) {
    return TRANSIENT.contains(statusCode);
  }

  public long exponentialDelay(int attempt) {
    long delay = baseDelayMillis;
    for (int i = 1; i < attempt; i++) {
      delay = Math.min(capMillis, delay * multiplier);
    }
    return Math.min(capMillis, delay);
  }

  public long fullJitterDelay(int attempt, RandomGenerator random) {
    return random.nextLong(exponentialDelay(attempt) + 1);
  }

  public int maxAttempts() {
    return maxAttempts;
  }
}
