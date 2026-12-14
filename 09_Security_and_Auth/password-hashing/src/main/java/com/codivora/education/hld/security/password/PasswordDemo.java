package com.codivora.education.hld.security.password;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class PasswordDemo {
  private static final String SHARED_PASSWORD = "sunshine";

  private PasswordDemo() {}

  public static void main(String[] args) {
    PasswordHasher hasher = new PasswordHasher(120_000, 16, Optional.empty());
    signUpWithPerUserSalt(hasher);
    loginVerification(hasher);
    fastVersusSlow();
    costTuning();
    serverSidePepper();
    rainbowTable();
  }

  private static void signUpWithPerUserSalt(PasswordHasher hasher) {
    section("1. Sign-up: identical passwords, different per-user salts -> different hashes");
    StoredCredential ann = hasher.register(SHARED_PASSWORD);
    StoredCredential bob = hasher.register(SHARED_PASSWORD);
    print("ann  -> " + ann.stored());
    print("bob  -> " + bob.stored());
    print(
        "same password, unequal stored hashes = "
            + !ann.hashB64().equals(bob.hashB64())
            + " (a precomputed rainbow table matches neither)");
  }

  private static void loginVerification(PasswordHasher hasher) {
    section("2. Login: recompute the hash, constant-time compare");
    StoredCredential cred = hasher.register("correct horse battery staple");
    print("right password verifies = " + hasher.verify("correct horse battery staple", cred));
    print(
        "wrong password verifies = "
            + hasher.verify("Tr0ub4dour&3", cred)
            + " (constant-time compare defeats timing attacks)");
  }

  private static void fastVersusSlow() {
    section("3. Slow by design: throughput is the real defence (salt alone is not enough)");
    byte[] salt = "static-demo-salt".getBytes(StandardCharsets.UTF_8);
    PasswordHasher slow = new PasswordHasher(120_000, 16, Optional.empty());

    long fastStart = System.nanoTime();
    int fastRuns = 300_000;
    for (int i = 0; i < fastRuns; i++) {
      FastHasher.sha256("guess" + i, salt);
    }
    double fastRate = fastRuns / seconds(System.nanoTime() - fastStart);

    long slowStart = System.nanoTime();
    int slowRuns = 40;
    for (int i = 0; i < slowRuns; i++) {
      slow.derive("guess" + i, salt, 120_000);
    }
    double slowRate = slowRuns / seconds(System.nanoTime() - slowStart);

    print(String.format("SHA-256 (fast hash) ~ %,.0f guesses/sec", fastRate));
    print(String.format("PBKDF2  (slow hash) ~ %,.0f guesses/sec", slowRate));
    print("a 1-billion-guess offline campaign would take:");
    print("  against SHA-256 -> " + humanize(1_000_000_000.0 / fastRate));
    print("  against PBKDF2  -> " + humanize(1_000_000_000.0 / slowRate) + " (economically dead)");
  }

  private static void costTuning() {
    section("4. Cost tuning: raise iterations until one hash costs ~100-250ms");
    byte[] salt = "static-demo-salt".getBytes(StandardCharsets.UTF_8);
    for (int iterations : new int[] {50_000, 100_000, 200_000, 400_000}) {
      PasswordHasher hasher = new PasswordHasher(iterations, 16, Optional.empty());
      long start = System.nanoTime();
      hasher.derive("benchmark", salt, iterations);
      double ms = (System.nanoTime() - start) / 1_000_000.0;
      print(String.format("iterations=%,d -> %.1f ms per hash", iterations, ms));
    }
    print("one real login is unaffected; a billion-guess attack pays the cost a billion times");
  }

  private static void serverSidePepper() {
    section("5. Pepper: a vault-held server secret the leaked DB does not contain");
    byte[] pepper = "vault://pepper/v1".getBytes(StandardCharsets.UTF_8);
    PasswordHasher withPepper = new PasswordHasher(120_000, 16, Optional.of(pepper));
    StoredCredential cred = withPepper.register("hunter2");

    PasswordHasher attacker = new PasswordHasher(120_000, 16, Optional.empty());
    print("attacker has salt+hash+iterations but not the pepper");
    print("right password without pepper = " + attacker.verify("hunter2", cred) + " (still fails)");
    print("right password with pepper    = " + withPepper.verify("hunter2", cred));
  }

  private static void rainbowTable() {
    section("6. Rainbow table: precompute beats unsalted hashes, per-user salt defeats it");
    String[] dictionary = {"123456", "password", "sunshine", "qwerty", "letmein"};
    byte[] noSalt = new byte[0];
    Map<String, String> precomputed =
        Arrays.stream(dictionary)
            .collect(
                Collectors.toMap(
                    candidate -> hex(FastHasher.sha256(candidate, noSalt)),
                    candidate -> candidate,
                    (first, second) -> second));
    print("attacker precomputed sha256 for " + dictionary.length + " common passwords");

    String unsaltedStolen = hex(FastHasher.sha256(SHARED_PASSWORD, noSalt));
    print(
        "UNSALTED hash lookup -> cracked as '"
            + precomputed.get(unsaltedStolen)
            + "' (instant, no work)");

    byte[] perUserSalt = "a1b2c3d4".getBytes(StandardCharsets.UTF_8);
    String saltedStolen = hex(FastHasher.sha256(SHARED_PASSWORD, perUserSalt));
    print(
        "SALTED hash lookup   -> "
            + (precomputed.containsKey(saltedStolen) ? "cracked" : "miss")
            + " (the precompute is worthless; attacker must brute-force each user)");
  }

  private static double seconds(long nanos) {
    return nanos / 1_000_000_000.0;
  }

  private static String humanize(double totalSeconds) {
    if (totalSeconds < 1) {
      return String.format("%.3f seconds", totalSeconds);
    }
    if (totalSeconds < 3600) {
      return String.format("%.1f seconds", totalSeconds);
    }
    if (totalSeconds < 86_400) {
      return String.format("%.1f hours", totalSeconds / 3600);
    }
    if (totalSeconds < 31_536_000L) {
      return String.format("%.1f days", totalSeconds / 86_400);
    }
    return String.format("%.1f years", totalSeconds / 31_536_000L);
  }

  private static String hex(byte[] bytes) {
    StringBuilder sb = new StringBuilder(bytes.length * 2);
    for (byte b : bytes) {
      sb.append(Character.forDigit((b >> 4) & 0xf, 16));
      sb.append(Character.forDigit(b & 0xf, 16));
    }
    return sb.toString();
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
