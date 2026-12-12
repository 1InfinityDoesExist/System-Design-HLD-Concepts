package com.codivora.education.hld.estimation;

public final class Estimator {
  private static final double HEADROOM = 1.5d;

  private Estimator() {}

  public static CapacityEstimate estimate(Workload w) {
    double writeQpsAvg = w.writesPerDay() / Sizes.SECONDS_PER_DAY;
    double readQpsAvg = w.readsPerDay() / Sizes.SECONDS_PER_DAY;
    double writeQpsPeak = writeQpsAvg * w.peakFactor();
    double readQpsPeak = readQpsAvg * w.peakFactor();
    double ratio = writeQpsAvg == 0 ? 0 : readQpsAvg / writeQpsAvg;

    double storagePerDay = w.writesPerDay() * w.recordBytes();
    double storagePerYear = storagePerDay * Sizes.DAYS_PER_YEAR;
    double retainedTotal = storagePerYear * w.retentionYears();
    double mediaPerDay = w.writesPerDay() * w.mediaAttachRate() * w.mediaBytes();

    double bandwidth = readQpsPeak * w.readPayloadBytes();
    double cache = storagePerDay * w.hotSetFraction();

    int rawServers = ServerTier.APP.nodesFor(readQpsPeak);
    int provisionedServers = (int) Math.ceil(rawServers * HEADROOM);

    return new CapacityEstimate(
        writeQpsAvg,
        writeQpsPeak,
        readQpsAvg,
        readQpsPeak,
        ratio,
        storagePerDay,
        storagePerYear,
        retainedTotal,
        mediaPerDay,
        bandwidth,
        cache,
        rawServers,
        provisionedServers);
  }
}
