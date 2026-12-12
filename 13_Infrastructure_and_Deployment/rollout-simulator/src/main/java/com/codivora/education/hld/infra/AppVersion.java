package com.codivora.education.hld.infra;

public record AppVersion(String channel, String label, double errorRate, int p99Millis) {
  public static AppVersion v1() {
    return new AppVersion("v1", "api:v1", 0.002, 90);
  }

  public static AppVersion healthyV2() {
    return new AppVersion("v2", "api:v2", 0.003, 95);
  }

  public static AppVersion badV2() {
    return new AppVersion("v2", "api:v2-bad", 0.40, 420);
  }
}
