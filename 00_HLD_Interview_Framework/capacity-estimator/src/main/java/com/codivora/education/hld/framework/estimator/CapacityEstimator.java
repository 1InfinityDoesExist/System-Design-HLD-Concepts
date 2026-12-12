package com.codivora.education.hld.framework.estimator;

import java.util.ArrayList;
import java.util.List;

final class CapacityEstimator {

  private static final long SECONDS_PER_DAY = 86_400L;
  private static final int DAYS_PER_YEAR = 365;

  CapacityEstimate estimate(WorkloadInput in) {
    double totalReqPerDay = (double) in.dau() * in.requestsPerUserPerDay();
    double avgQps = totalReqPerDay / SECONDS_PER_DAY;
    double peakQps = avgQps * in.peakFactor();

    double writeFraction = 1.0 / (in.readsPerWrite() + 1);
    double readFraction = 1.0 - writeFraction;
    double writeQps = avgQps * writeFraction;
    double readQps = avgQps * readFraction;

    double writesPerDay = totalReqPerDay * writeFraction;
    double readsPerDay = totalReqPerDay * readFraction;

    double storagePerDay = writesPerDay * in.avgPayloadBytes();
    double storagePerYear = storagePerDay * DAYS_PER_YEAR * in.replicationFactor();
    double storageRetention = storagePerYear * in.retentionYears();

    double ingress = writeQps * in.avgPayloadBytes();
    double egress = readQps * in.avgPayloadBytes();
    double cacheBytes = readsPerDay * in.avgPayloadBytes() * in.cacheHotFraction();

    List<String> conclusions = buildConclusions(in, peakQps, storagePerYear, egress);

    return new CapacityEstimate(
        in,
        avgQps,
        peakQps,
        readQps,
        writeQps,
        readQps * in.peakFactor(),
        writeQps * in.peakFactor(),
        storagePerDay,
        storagePerYear,
        storageRetention,
        ingress,
        egress,
        cacheBytes,
        conclusions);
  }

  private List<String> buildConclusions(
      WorkloadInput in, double peakQps, double storagePerYear, double egress) {
    List<String> out = new ArrayList<>();
    if (peakQps > 100_000) {
      out.add(
          "peak "
              + Humanize.perSecond(peakQps)
              + " > 100K -> shard the DB from day one and add read replicas");
    } else if (peakQps > 12_000) {
      out.add(
          "peak "
              + Humanize.perSecond(peakQps)
              + " (12K..100K) -> single primary + read replicas + cache; no sharding yet");
    } else {
      out.add(
          "peak "
              + Humanize.perSecond(peakQps)
              + " <= 12K -> one well-provisioned DB node handles this");
    }
    if (in.readsPerWrite() >= 10) {
      out.add(
          "read:write "
              + in.readsPerWrite()
              + ":1 -> read-heavy: cache hot keys + read"
              + " replicas; consider fan-out-on-write");
    } else if (in.readsPerWrite() <= 1) {
      out.add(
          "read:write "
              + in.readsPerWrite()
              + ":1 -> write-heavy: write-optimized (LSM)"
              + " store, shard by write key");
    }
    if (storagePerYear > 1_000_000_000_000d) {
      out.add(
          "storage "
              + Humanize.bytes(storagePerYear)
              + "/yr > 1 TB -> plan sharding / tiered (hot vs cold) storage");
    }
    if (egress > 100_000_000d) {
      out.add(
          "read egress " + Humanize.bytes(egress) + "/s -> push large/static payloads to a CDN");
    }
    return out;
  }
}
