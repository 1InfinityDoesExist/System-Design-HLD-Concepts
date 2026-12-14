package com.codivora.education.hld.cap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class QuorumCluster {

  private final List<Replica> replicas = new ArrayList<>();
  private final Map<String, Long> latestVersion = new HashMap<>();
  private final int n;
  private long clock;

  QuorumCluster(int n) {
    if (n <= 0) throw new IllegalArgumentException("n must be positive");
    this.n = n;
    IntStream.range(0, n).mapToObj(Replica::new).forEach(replicas::add);
  }

  int n() {
    return n;
  }

  long writeToSet(String key, String value, List<Integer> writeSet) {
    long version = ++clock;
    VersionedValue vv = new VersionedValue(value, version);
    writeSet.forEach(id -> replicas.get(id).apply(key, vv));
    latestVersion.merge(key, version, Math::max);
    return version;
  }

  ReadOutcome readFromSet(String key, List<Integer> readSet) {
    VersionedValue best = newest(readSet.stream().map(id -> replicas.get(id).get(key)));
    boolean stale = best.version() < latestVersion.getOrDefault(key, 0L);
    return ReadOutcome.ok(best.value(), best.version(), stale, readSet.size(), readSet.size());
  }

  WriteOutcome writeQuorum(
      String key, String value, int w, Posture posture, Set<Integer> reachable) {
    int available = reachable.size();
    if (available < w && posture == Posture.CP) {
      return WriteOutcome.refused(available, w);
    }
    long version = ++clock;
    VersionedValue vv = new VersionedValue(value, version);
    reachable.forEach(id -> replicas.get(id).apply(key, vv));
    latestVersion.merge(key, version, Math::max);
    return WriteOutcome.ok(version, available, w);
  }

  ReadOutcome readQuorum(String key, int r, Posture posture, Set<Integer> reachable) {
    int available = reachable.size();
    if (available < r && posture == Posture.CP) {
      return ReadOutcome.refused(available, r);
    }
    VersionedValue best = newest(reachable.stream().map(id -> replicas.get(id).get(key)));
    boolean stale = best.version() < latestVersion.getOrDefault(key, 0L);
    return ReadOutcome.ok(best.value(), best.version(), stale, available, r);
  }

  long readRepair(String key) {
    VersionedValue best = newest(replicas.stream().map(replica -> replica.get(key)));
    replicas.forEach(replica -> replica.apply(key, best));
    return best.version();
  }

  List<Integer> nodeRange(int fromInclusive, int count) {
    return IntStream.range(0, count).mapToObj(i -> fromInclusive + i).collect(Collectors.toList());
  }

  private static VersionedValue newest(Stream<VersionedValue> candidates) {
    return candidates.reduce(
        VersionedValue.ABSENT, (best, candidate) -> candidate.newerThan(best) ? candidate : best);
  }
}
