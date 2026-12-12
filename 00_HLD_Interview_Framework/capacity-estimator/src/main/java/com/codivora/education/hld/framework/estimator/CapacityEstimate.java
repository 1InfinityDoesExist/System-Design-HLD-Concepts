package com.codivora.education.hld.framework.estimator;

import java.util.List;

record CapacityEstimate(
    WorkloadInput input,
    double avgQps,
    double peakQps,
    double readQps,
    double writeQps,
    double peakReadQps,
    double peakWriteQps,
    double storagePerDayBytes,
    double storagePerYearBytes,
    double storageRetentionBytes,
    double ingressBytesPerSec,
    double egressBytesPerSec,
    double cacheBytes,
    List<String> conclusions) {}
