package com.codivora.education.hld.framework.scoping;

record NonFunctionalRequirements(
    long dau,
    long peakQps,
    int readsPerWrite,
    int p99LatencyMs,
    double availabilityPercent,
    boolean durable,
    long storagePerYearBytes,
    long avgPayloadBytes) {

  NonFunctionalRequirements {
    if (dau <= 0) throw new IllegalArgumentException("dau must be positive");
    if (peakQps <= 0) throw new IllegalArgumentException("peakQps must be positive");
    if (readsPerWrite < 0) throw new IllegalArgumentException("readsPerWrite must be >= 0");
    if (p99LatencyMs <= 0) throw new IllegalArgumentException("latency must be positive");
    if (availabilityPercent <= 0 || availabilityPercent >= 100)
      throw new IllegalArgumentException("availability must be in (0,100)");
    if (storagePerYearBytes <= 0) throw new IllegalArgumentException("storage must be positive");
    if (avgPayloadBytes <= 0) throw new IllegalArgumentException("payload must be positive");
  }

  String downtimePerYear() {
    double downSeconds = (1.0 - availabilityPercent / 100.0) * 365 * 24 * 3600;
    if (downSeconds >= 86_400) return String.format("%.1f days", downSeconds / 86_400);
    if (downSeconds >= 3_600) return String.format("%.1f hours", downSeconds / 3_600);
    return String.format("%.1f minutes", downSeconds / 60);
  }
}
