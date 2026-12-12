package com.codivora.education.hld.framework.estimator;

record WorkloadInput(
    String system,
    long dau,
    double requestsPerUserPerDay,
    int readsPerWrite,
    long avgPayloadBytes,
    int retentionYears,
    double peakFactor,
    int replicationFactor,
    double cacheHotFraction) {

  WorkloadInput {
    if (system == null || system.isBlank()) throw new IllegalArgumentException("system required");
    if (dau <= 0) throw new IllegalArgumentException("dau must be positive");
    if (requestsPerUserPerDay <= 0)
      throw new IllegalArgumentException("requests/user must be positive");
    if (readsPerWrite < 0) throw new IllegalArgumentException("readsPerWrite must be >= 0");
    if (avgPayloadBytes <= 0) throw new IllegalArgumentException("payload must be positive");
    if (retentionYears <= 0) throw new IllegalArgumentException("retention must be positive");
    if (peakFactor < 1) throw new IllegalArgumentException("peakFactor must be >= 1");
    if (replicationFactor <= 0) throw new IllegalArgumentException("replication must be positive");
    if (cacheHotFraction <= 0 || cacheHotFraction > 1)
      throw new IllegalArgumentException("cacheHotFraction must be in (0,1]");
  }
}
