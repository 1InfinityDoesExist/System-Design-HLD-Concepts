package com.codivora.education.hld.estimation;

public enum ServerTier {
  APP("app / web node", 5_000d),
  POSTGRES("postgres", 10_000d),
  REDIS("redis", 100_000d);

  private final String label;
  private final double perNodeQps;

  ServerTier(String label, double perNodeQps) {
    this.label = label;
    this.perNodeQps = perNodeQps;
  }

  public String label() {
    return label;
  }

  public double perNodeQps() {
    return perNodeQps;
  }

  public int nodesFor(double peakQps) {
    return (int) Math.ceil(peakQps / perNodeQps);
  }
}
