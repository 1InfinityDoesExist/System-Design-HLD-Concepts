package com.codivora.education.hld.framework.estimator;

import java.util.List;

public final class CapacityEstimatorDemo {

  private CapacityEstimatorDemo() {}

  public static void main(String[] args) {
    CapacityEstimator estimator = new CapacityEstimator();

    System.out.println("=== STEP 2: BACK-OF-ENVELOPE CAPACITY ESTIMATION ===");
    System.out.println("Trick: one day ~ 10^5 seconds (86,400). QPS = requests/day / 10^5.");
    System.out.println("Every number must end in a design conclusion, not just a figure.");
    System.out.println();

    WorkloadInput twitter =
        new WorkloadInput("Twitter home timeline", 300_000_000L, 20, 50, 300, 5, 3.0, 3, 0.2);
    print(estimator.estimate(twitter));

    WorkloadInput shortener =
        new WorkloadInput("URL shortener", 100_000_000L, 1, 100, 500, 5, 2.0, 3, 0.2);
    print(estimator.estimate(shortener));

    System.out.println("=== EDGE CASE: peak factor changes the sizing verdict ===");
    WorkloadInput flat =
        new WorkloadInput("Analytics ingest", 5_000_000L, 4, 0, 200, 2, 1.0, 3, 0.2);
    WorkloadInput bursty =
        new WorkloadInput("Analytics ingest (3x peak)", 5_000_000L, 4, 0, 200, 2, 3.0, 3, 0.2);
    print(estimator.estimate(flat));
    print(estimator.estimate(bursty));
    System.out.println("Same average load, different peak factor -> different provisioning.");
  }

  private static void print(CapacityEstimate e) {
    WorkloadInput in = e.input();
    System.out.println("--- " + in.system() + " ---");
    System.out.println(
        "inputs: DAU="
            + Humanize.count(in.dau())
            + " reqs/user/day="
            + trimD(in.requestsPerUserPerDay())
            + " read:write="
            + in.readsPerWrite()
            + ":1"
            + " payload="
            + Humanize.bytes(in.avgPayloadBytes())
            + " peak=x"
            + trimD(in.peakFactor())
            + " replication=x"
            + in.replicationFactor());
    System.out.println(
        "  avg QPS      : "
            + Humanize.perSecond(e.avgQps())
            + "  (read "
            + Humanize.perSecond(e.readQps())
            + " / write "
            + Humanize.perSecond(e.writeQps())
            + ")");
    System.out.println(
        "  peak QPS     : "
            + Humanize.perSecond(e.peakQps())
            + "  (read "
            + Humanize.perSecond(e.peakReadQps())
            + " / write "
            + Humanize.perSecond(e.peakWriteQps())
            + ")");
    System.out.println("  storage/day  : " + Humanize.bytes(e.storagePerDayBytes()));
    System.out.println(
        "  storage/year : "
            + Humanize.bytes(e.storagePerYearBytes())
            + "  (x"
            + in.replicationFactor()
            + " replication)");
    System.out.println(
        "  storage " + in.retentionYears() + "yr: " + Humanize.bytes(e.storageRetentionBytes()));
    System.out.println("  write ingress: " + Humanize.bytes(e.ingressBytesPerSec()) + "/s");
    System.out.println("  read egress  : " + Humanize.bytes(e.egressBytesPerSec()) + "/s");
    System.out.println(
        "  cache (hot "
            + (int) (in.cacheHotFraction() * 100)
            + "%): "
            + Humanize.bytes(e.cacheBytes())
            + "/day working set");
    System.out.println("  CONCLUSIONS:");
    List<String> conclusions = e.conclusions();
    for (String c : conclusions) System.out.println("    -> " + c);
    System.out.println();
  }

  private static String trimD(double v) {
    if (v == Math.floor(v)) return String.valueOf((long) v);
    return String.format("%.1f", v);
  }
}
