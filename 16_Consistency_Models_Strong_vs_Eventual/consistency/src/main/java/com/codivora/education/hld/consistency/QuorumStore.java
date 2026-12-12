package com.codivora.education.hld.consistency;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

final class QuorumStore {
  private final List<Replica> replicas;
  private final int replicaCount;
  private final int writeQuorum;
  private final int readQuorum;
  private long clock = 0;

  QuorumStore(int replicaCount, int writeQuorum, int readQuorum) {
    this.replicaCount = replicaCount;
    this.writeQuorum = writeQuorum;
    this.readQuorum = readQuorum;
    this.replicas =
        IntStream.rangeClosed(1, replicaCount).mapToObj(i -> new Replica("R" + i)).toList();
  }

  long seedAll(String key, String value) {
    VersionedValue versioned = new VersionedValue(value, ++clock);
    replicas.forEach(replica -> replica.write(key, versioned));
    return versioned.version();
  }

  long write(String key, String value) {
    VersionedValue versioned = new VersionedValue(value, ++clock);
    front(writeQuorum).forEach(replica -> replica.write(key, versioned));
    return versioned.version();
  }

  ReadResult read(String key) {
    return readFrom(key, back(readQuorum));
  }

  ReadResult readYourWrites(String key) {
    return readFrom(key, front(readQuorum));
  }

  ReadResult readWithRepair(String key) {
    List<Replica> readSet = back(readQuorum);
    ReadResult result = readFrom(key, readSet);
    if (result.value() != null) {
      readSet.forEach(replica -> replica.write(key, result.value()));
    }
    return result;
  }

  boolean strong() {
    return writeQuorum + readQuorum > replicaCount;
  }

  private ReadResult readFrom(String key, List<Replica> readSet) {
    VersionedValue latest =
        readSet.stream()
            .map(replica -> replica.read(key).orElse(null))
            .filter(Objects::nonNull)
            .max(Comparator.comparingLong(VersionedValue::version))
            .orElse(null);
    return new ReadResult(latest, readSet.stream().map(Replica::name).toList());
  }

  private List<Replica> front(int count) {
    return replicas.stream().limit(count).toList();
  }

  private List<Replica> back(int count) {
    return replicas.stream().skip(replicaCount - count).toList();
  }
}
