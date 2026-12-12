package com.codivora.education.hld.estimation;

public record CapacityEstimate(
    double writeQpsAvg,
    double writeQpsPeak,
    double readQpsAvg,
    double readQpsPeak,
    double readWriteRatio,
    double storagePerDayBytes,
    double storagePerYearBytes,
    double retainedTotalBytes,
    double mediaPerDayBytes,
    double bandwidthBytesPerSec,
    double cacheBytes,
    int rawAppServers,
    int provisionedAppServers) {

  public boolean mediaDominatesText() {
    return mediaPerDayBytes > storagePerDayBytes;
  }
}
