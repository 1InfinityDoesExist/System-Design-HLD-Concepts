package com.codivora.education.hld.estimation;

import java.util.List;

public final class EstimationDemo {
  private static final long P99_BUDGET_NANOS = 200_000_000L;

  private EstimationDemo() {}

  public static void main(String[] args) {
    List<Workload> workloads =
        List.of(
            Workload.named("generic social app")
                .dau(10_000_000)
                .perUser(2, 18)
                .recordBytes(1_000)
                .readPayloadBytes(1_000)
                .retentionYears(1)
                .peakFactor(3)
                .build(),
            Workload.named("url shortener (bit.ly-style)")
                .writesPerDay(3_333_333)
                .readsPerDay(333_333_333)
                .recordBytes(500)
                .readPayloadBytes(500)
                .retentionYears(5)
                .peakFactor(2)
                .build(),
            Workload.named("twitter-like (media check)")
                .dau(200_000_000)
                .perUser(2, 100)
                .recordBytes(300)
                .readPayloadBytes(300)
                .retentionYears(1)
                .peakFactor(3)
                .media(0.10, 200_000)
                .build());

    workloads.forEach(EstimationDemo::printEstimate);
    printLatencyLadder();
  }

  private static void printEstimate(Workload w) {
    CapacityEstimate e = Estimator.estimate(w);
    System.out.println("======================================================================");
    System.out.println("WORKLOAD: " + w.name());
    System.out.println(
        "  assumptions: writes/day="
            + Sizes.count(w.writesPerDay())
            + " reads/day="
            + Sizes.count(w.readsPerDay())
            + " record="
            + Sizes.bytes(w.recordBytes())
            + " payload="
            + Sizes.bytes(w.readPayloadBytes())
            + " retention="
            + (long) w.retentionYears()
            + "y peak=x"
            + (long) w.peakFactor());

    System.out.println("\n  [1] QPS  (÷ 10^5 s/day, reads and writes SEPARATELY)");
    System.out.println(
        "      write: "
            + Sizes.qps(e.writeQpsAvg())
            + " avg -> "
            + Sizes.qps(e.writeQpsPeak())
            + " peak");
    System.out.println(
        "      read : "
            + Sizes.qps(e.readQpsAvg())
            + " avg -> "
            + Sizes.qps(e.readQpsPeak())
            + " peak");
    System.out.println(
        "      read:write ratio = "
            + String.format("%.0f:1", e.readWriteRatio())
            + "  -> "
            + shapeConclusion(e.readWriteRatio()));

    System.out.println("\n  [2] STORAGE  (writes/day x record size)");
    System.out.println("      text/day  = " + Sizes.bytes(e.storagePerDayBytes()));
    System.out.println("      text/year = " + Sizes.bytes(e.storagePerYearBytes()));
    System.out.println(
        "      retained  = "
            + Sizes.bytes(e.retainedTotalBytes())
            + " over "
            + (long) w.retentionYears()
            + "y");
    if (e.mediaPerDayBytes() > 0) {
      System.out.println(
          "      media/day = "
              + Sizes.bytes(e.mediaPerDayBytes())
              + "  (attach "
              + (long) (w.mediaAttachRate() * 100)
              + "% x "
              + Sizes.bytes(w.mediaBytes())
              + ")");
      System.out.println(
          "      MEDIA CHECK: "
              + (e.mediaDominatesText()
                  ? "media DWARFS text -> object store + CDN, DB holds text + pointers"
                  : "text dominates media"));
    }

    System.out.println("\n  [3] BANDWIDTH  (peak read QPS x payload)");
    System.out.println("      egress = " + Sizes.bytes(e.bandwidthBytesPerSec()) + "/s");

    System.out.println(
        "\n  [4] CACHE  (hot set = last day's records x "
            + (long) (w.hotSetFraction() * 100)
            + "%)");
    long redisNodes = (long) Math.ceil(e.cacheBytes() / (16d * Sizes.GB));
    System.out.println(
        "      hot set = "
            + Sizes.bytes(e.cacheBytes())
            + "  -> "
            + Math.max(1, redisNodes)
            + " redis node(s) at 16GB each");

    System.out.println(
        "\n  [5] SERVERS  (peak read QPS ÷ "
            + (long) ServerTier.APP.perNodeQps()
            + "/node app tier)");
    System.out.println(
        "      raw = "
            + e.rawAppServers()
            + " -> provisioned "
            + e.provisionedAppServers()
            + " with 1.5x headroom across AZs");
    System.out.println();
  }

  private static String shapeConclusion(double ratio) {
    if (ratio >= 10) {
      return "READ-heavy: caches + read replicas + precomputed views (fan-out-on-write)";
    }
    if (ratio <= 0.1) {
      return "WRITE-heavy: LSM store + partitioning + async/batched ingestion";
    }
    return "MIXED: separate read/write paths (CQRS)";
  }

  private static void printLatencyLadder() {
    System.out.println("======================================================================");
    System.out.println("LATENCY LADDER — is p99 < 200ms physically possible?");
    List<LatencyLadder> localPath =
        List.of(LatencyLadder.SAME_DC_RTT, LatencyLadder.SAME_DC_RTT, LatencyLadder.DISK_SEEK);
    System.out.println("  path A (all same-DC): cache hop + redis + DB disk-seek on miss");
    localPath.forEach(
        hop -> System.out.println("      " + hop.label() + " = " + Sizes.millis(hop.nanos())));
    long localTotal = LatencyLadder.totalNanos(localPath);
    System.out.println(
        "      SUM = "
            + Sizes.millis(localTotal)
            + "  -> "
            + (LatencyLadder.withinBudget(localPath, P99_BUDGET_NANOS)
                ? "FITS the 200ms budget"
                : "BLOWS the budget"));

    List<LatencyLadder> crossPath =
        List.of(
            LatencyLadder.SAME_DC_RTT,
            LatencyLadder.SAME_DC_RTT,
            LatencyLadder.DISK_SEEK,
            LatencyLadder.CROSS_CONTINENT_RTT);
    long crossTotal = LatencyLadder.totalNanos(crossPath);
    System.out.println("  path B: same path + ONE cross-continent hop");
    System.out.println(
        "      SUM = "
            + Sizes.millis(crossTotal)
            + "  -> one 150ms hop eats "
            + String.format(
                "%.0f%%", 100.0 * LatencyLadder.CROSS_CONTINENT_RTT.nanos() / crossTotal)
            + " of the path -> geo-replicate, keep the hop local");
  }
}
