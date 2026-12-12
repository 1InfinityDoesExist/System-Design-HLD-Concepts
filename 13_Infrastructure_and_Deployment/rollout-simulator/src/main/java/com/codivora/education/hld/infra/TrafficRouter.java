package com.codivora.education.hld.infra;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.random.RandomGenerator;

public final class TrafficRouter {
  public record RouteResult(MetricsSnapshot v1, MetricsSnapshot v2, double weightV2) {}

  private final RandomGenerator random;

  public TrafficRouter(RandomGenerator random) {
    this.random = random;
  }

  public RouteResult route(Fleet fleet, OptionalDouble explicitWeightV2, int requests) {
    long readyV1 = fleet.readyCount("v1");
    long readyV2 = fleet.readyCount("v2");
    double weightV2 = resolveWeight(explicitWeightV2, readyV1, readyV2);
    Optional<AppVersion> v1Version = fleet.anyReadyVersion("v1");
    Optional<AppVersion> v2Version = fleet.anyReadyVersion("v2");

    int v1Req = 0;
    int v1Err = 0;
    int v2Req = 0;
    int v2Err = 0;
    for (int i = 0; i < requests; i++) {
      boolean toV2 = readyV2 > 0 && random.nextDouble() < weightV2;
      if (toV2) {
        v2Req++;
        if (random.nextDouble() < v2Version.orElseThrow().errorRate()) {
          v2Err++;
        }
      } else if (readyV1 > 0) {
        v1Req++;
        if (random.nextDouble() < v1Version.orElseThrow().errorRate()) {
          v1Err++;
        }
      }
    }
    return new RouteResult(
        new MetricsSnapshot("v1", v1Req, v1Err), new MetricsSnapshot("v2", v2Req, v2Err), weightV2);
  }

  private static double resolveWeight(OptionalDouble explicit, long readyV1, long readyV2) {
    if (explicit.isPresent()) {
      return readyV2 == 0 ? 0.0 : explicit.getAsDouble();
    }
    long total = readyV1 + readyV2;
    return total == 0 ? 0.0 : (double) readyV2 / total;
  }
}
