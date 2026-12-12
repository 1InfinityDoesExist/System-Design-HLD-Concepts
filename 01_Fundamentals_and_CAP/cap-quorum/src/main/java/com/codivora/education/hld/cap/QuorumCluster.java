package com.codivora.education.hld.cap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class QuorumCluster {

  private final List<Replica> replicas = new ArrayList<>();
  private final Map<String, Long> latestVersion = new HashMap<>();
  private final int n;
  private long clock;

  QuorumCluster(int n) {
    if (n <= 0) throw new IllegalArgumentException("n must be positive");
    this.n = n;
    for (int i = 0; i < n; i++) replicas.add(new Replica(i));
  }

  int n() {
    return n;
  }

  long writeToSet(String key, String value, List<Integer> writeSet) {
    long version = ++clock;
    VersionedValue vv = new VersionedValue(value, version);
    for (int id : writeSet) replicas.get(id).apply(key, vv);
    latestVersion.merge(key, version, Math::max);
    return version;
  }

  ReadOutcome readFromSet(String key, List<Integer> readSet) {
    VersionedValue best = VersionedValue.ABSENT;
    for (int id : readSet) {
      VersionedValue vv = replicas.get(id).get(key);
      if (vv.newerThan(best)) best = vv;
    }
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
    for (int id : reachable) replicas.get(id).apply(key, vv);
    latestVersion.merge(key, version, Math::max);
    return WriteOutcome.ok(version, available, w);
  }

  ReadOutcome readQuorum(String key, int r, Posture posture, Set<Integer> reachable) {
    int available = reachable.size();
    if (available < r && posture == Posture.CP) {
      return ReadOutcome.refused(available, r);
    }
    VersionedValue best = VersionedValue.ABSENT;
    for (int id : reachable) {
      VersionedValue vv = replicas.get(id).get(key);
      if (vv.newerThan(best)) best = vv;
    }
    boolean stale = best.version() < latestVersion.getOrDefault(key, 0L);
    return ReadOutcome.ok(best.value(), best.version(), stale, available, r);
  }

  long readRepair(String key) {
    VersionedValue best = VersionedValue.ABSENT;
    for (Replica replica : replicas) {
      VersionedValue vv = replica.get(key);
      if (vv.newerThan(best)) best = vv;
    }
    for (Replica replica : replicas) replica.apply(key, best);
    return best.version();
  }

  List<Integer> nodeRange(int fromInclusive, int count) {
    List<Integer> ids = new ArrayList<>();
    for (int i = 0; i < count; i++) ids.add(fromInclusive + i);
    return ids;
  }
}
