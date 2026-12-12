package com.codivora.education.hld.infra;

public record MetricsSnapshot(String channel, int requests, int errors) {
  public double errorRate() {
    return requests == 0 ? 0.0 : (double) errors / requests;
  }

  public String describe() {
    return String.format("%s: %d req, %.1f%% errors", channel, requests, 100 * errorRate());
  }
}
