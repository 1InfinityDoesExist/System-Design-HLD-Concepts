package com.codivora.education.hld.estimation;

import java.util.List;

public enum LatencyLadder {
  L1_CACHE("L1 cache reference", 1L),
  BRANCH_MISPREDICT("branch mispredict", 3L),
  RAM_REFERENCE("main memory (RAM) reference", 100L),
  NET_1KB("send 1KB over 1 Gbps net", 10_000L),
  SSD_RANDOM_READ("SSD random read", 100_000L),
  SAME_DC_RTT("same-datacenter round trip", 500_000L),
  SSD_READ_1MB("read 1MB from SSD", 1_000_000L),
  DISK_SEEK("disk seek", 10_000_000L),
  DISK_READ_1MB("read 1MB from spinning disk", 20_000_000L),
  CROSS_CONTINENT_RTT("cross-continent round trip", 150_000_000L);

  private final String label;
  private final long nanos;

  LatencyLadder(String label, long nanos) {
    this.label = label;
    this.nanos = nanos;
  }

  public String label() {
    return label;
  }

  public long nanos() {
    return nanos;
  }

  public static long totalNanos(List<LatencyLadder> path) {
    return path.stream().mapToLong(LatencyLadder::nanos).sum();
  }

  public static boolean withinBudget(List<LatencyLadder> path, long budgetNanos) {
    return totalNanos(path) <= budgetNanos;
  }
}
