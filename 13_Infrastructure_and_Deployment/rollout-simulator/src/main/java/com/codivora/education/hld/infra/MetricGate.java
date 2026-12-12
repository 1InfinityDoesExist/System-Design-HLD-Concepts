package com.codivora.education.hld.infra;

public final class MetricGate {
  public record Decision(boolean promote, String reason) {}

  private final double absoluteCeiling;
  private final double relativeMargin;

  public MetricGate(double absoluteCeiling, double relativeMargin) {
    this.absoluteCeiling = absoluteCeiling;
    this.relativeMargin = relativeMargin;
  }

  public Decision evaluate(MetricsSnapshot canary, MetricsSnapshot baseline) {
    if (canary.errorRate() > absoluteCeiling) {
      return new Decision(
          false,
          String.format(
              "canary %.1f%% > ceiling %.1f%%", 100 * canary.errorRate(), 100 * absoluteCeiling));
    }
    if (canary.errorRate() > baseline.errorRate() + relativeMargin) {
      return new Decision(
          false,
          String.format(
              "canary %.1f%% exceeds concurrent baseline %.1f%% by margin",
              100 * canary.errorRate(), 100 * baseline.errorRate()));
    }
    return new Decision(
        true,
        String.format(
            "canary %.1f%% within baseline %.1f%%",
            100 * canary.errorRate(), 100 * baseline.errorRate()));
  }
}
