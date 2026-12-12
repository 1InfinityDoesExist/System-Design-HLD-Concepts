package com.codivora.education.hld.observability;

import java.security.SecureRandom;

public final class Ids {
  private static final SecureRandom RANDOM = new SecureRandom();
  private static final char[] HEX = "0123456789abcdef".toCharArray();

  private Ids() {}

  public static String traceId() {
    return hex(16);
  }

  public static String spanId() {
    return hex(8);
  }

  private static String hex(int bytes) {
    byte[] buffer = new byte[bytes];
    RANDOM.nextBytes(buffer);
    StringBuilder sb = new StringBuilder(bytes * 2);
    for (byte b : buffer) {
      sb.append(HEX[(b >> 4) & 0xf]);
      sb.append(HEX[b & 0xf]);
    }
    return sb.toString();
  }
}
