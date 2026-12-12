package com.codivora.education.hld.reliability;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public final class ResilienceDemo {
  private ResilienceDemo() {}

  public static void main(String[] args) {
    timeoutArmor();
    retryArmor();
    circuitBreakerArmor();
    bulkheadArmor();
  }

  private static void timeoutArmor() {
    section("1. Timeout: the client default is infinity, and that is the cascade's fuel");
    long p99 = 80;
    long timeout = 500;
    long hangLatency = 30_000;
    print("recommendations p99=" + p99 + "ms; set timeout just above it -> " + timeout + "ms");
    print(
        "dependency hangs ("
            + hangLatency
            + "ms). without a timeout the thread is held "
            + hangLatency
            + "ms while requests pile up -> pool exhausted -> cascade");
    print(
        "with the timeout the call aborts at "
            + timeout
            + "ms, frees the thread, returns a "
            + "fallback (slow is worse than dead)");
  }

  private static void retryArmor() {
    section("2. Retry: transient-only, exponential backoff + jitter, idempotent, budgeted");
    RetryPolicy policy = new RetryPolicy(5, 1000, 8000, 2);
    print(
        "retryable? 503="
            + policy.isRetryable(503)
            + " 429="
            + policy.isRetryable(429)
            + " 400="
            + policy.isRetryable(400)
            + " 409="
            + policy.isRetryable(409)
            + " (never retry a 4xx: your request is wrong, again won't help)");

    StringBuilder schedule = new StringBuilder();
    for (int attempt = 1; attempt <= policy.maxAttempts(); attempt++) {
      schedule.append(policy.exponentialDelay(attempt)).append(attempt == 5 ? "" : ", ");
    }
    print("backoff schedule (ms) = " + schedule + " (capped)");

    retryStorm(policy);
    idempotentRetry();
    retryBudget();
  }

  private static void retryStorm(RetryPolicy policy) {
    int clients = 10_000;
    int[] noJitter = new int[11];
    int[] withJitter = new int[11];
    Random random = new Random(42);
    long window = policy.exponentialDelay(1);
    for (int i = 0; i < clients; i++) {
      noJitter[(int) (window / 100)]++;
      long jittered = policy.fullJitterDelay(1, random);
      withJitter[(int) Math.min(10, jittered / 100)]++;
    }
    print("10,000 clients fail together, then retry:");
    print("  no jitter  -> peak " + max(noJitter) + " retries in one 100ms slot (a self-DDoS)");
    print(
        "  full jitter-> peak "
            + max(withJitter)
            + " retries in any 100ms slot (spread over the window)");
  }

  private static void idempotentRetry() {
    IdempotencyStore store = new IdempotencyStore();
    store.execute("charge-abc-123", () -> "charged $50");
    store.execute("charge-abc-123", () -> "charged $50");
    print(
        "idempotency key reused across a timeout retry -> executions = "
            + store.executions()
            + " (one charge, not two)");

    IdempotencyStore unsafe = new IdempotencyStore();
    unsafe.execute("req-1", () -> "charged $50");
    unsafe.execute("req-2", () -> "charged $50");
    print(
        "no key (each retry is a new request) -> executions = "
            + unsafe.executions()
            + " (double charge)");
  }

  private static void retryBudget() {
    int requests = 10_000;
    int naiveRetries = requests;
    int budgeted = requests / 10;
    print(
        "during an outage, naive retries add "
            + naiveRetries
            + " calls (load "
            + (requests + naiveRetries)
            + ", 2.0x) exactly when capacity is lowest");
    print(
        "a 10% retry budget caps that at "
            + budgeted
            + " (load "
            + (requests + budgeted)
            + ", 1.1x) -> the ambulance stops blocking the road");
  }

  private static void circuitBreakerArmor() {
    section("3. Circuit breaker: CLOSED -> OPEN -> HALF_OPEN, giving the dependency air");
    AtomicLong now = new AtomicLong(0);
    CircuitBreaker breaker = new CircuitBreaker(3, 1000, now::get);
    FlakyDependency dependency = new FlakyDependency(5000);
    int hits = 0;
    int fastFails = 0;
    for (long t = 0; t <= 6000; t += 500) {
      now.set(t);
      if (breaker.allowRequest()) {
        CircuitBreaker.State mode = breaker.state();
        boolean ok = dependency.callSucceeds(t);
        if (ok) {
          breaker.onSuccess();
        } else {
          breaker.onFailure();
        }
        hits++;
        String label = mode == CircuitBreaker.State.HALF_OPEN ? "HALF_OPEN probe" : "CLOSED call  ";
        print(
            String.format(
                "t=%4dms  %s -> %-7s  state now %s",
                t, label, ok ? "OK" : "FAIL", breaker.state()));
      } else {
        fastFails++;
        print(String.format("t=%4dms  FAST-FAIL (serve fallback)  state %s", t, breaker.state()));
      }
    }
    print(
        "dependency was actually called "
            + hits
            + " times; "
            + fastFails
            + " requests fast-failed while OPEN -> that silence is the air it needs to recover");
  }

  private static void bulkheadArmor() {
    section("4. Bulkhead: one slow dependency drowns only its own compartment");
    Bulkhead shared = new Bulkhead("shared", 40);
    for (int i = 0; i < 40; i++) {
      shared.tryAcquire();
    }
    int sharedCheckout = 0;
    for (int i = 0; i < 30; i++) {
      if (shared.tryAcquire()) {
        sharedCheckout++;
      }
    }
    print(
        "SHARED pool(40): recommendations floods all 40 -> checkout served "
            + sharedCheckout
            + "/30 (starved, unrelated feature dies)");

    Bulkhead recommendations = new Bulkhead("recommendations", 10);
    Bulkhead checkout = new Bulkhead("checkout", 30);
    for (int i = 0; i < 40; i++) {
      recommendations.tryAcquire();
    }
    int isolatedCheckout = 0;
    for (int i = 0; i < 30; i++) {
      if (checkout.tryAcquire()) {
        isolatedCheckout++;
      }
    }
    print(
        "BULKHEAD: recommendations(10) fills + rejects "
            + recommendations.rejected()
            + ", checkout(30) served "
            + isolatedCheckout
            + "/30 (the store stays open)");
  }

  private static int max(int[] values) {
    int best = 0;
    for (int value : values) {
      best = Math.max(best, value);
    }
    return best;
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
