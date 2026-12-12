package com.codivora.education.hld.infra;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Fleet {
  private final int warmupTicks;
  private final List<Pod> pods = new ArrayList<>();
  private int nextId = 1;

  public Fleet(int warmupTicks) {
    this.warmupTicks = warmupTicks;
  }

  public void launch(AppVersion version, int count) {
    for (int i = 0; i < count; i++) {
      pods.add(new Pod(nextId++, version, warmupTicks));
    }
  }

  public Optional<Pod> retireOne(String channel) {
    for (int i = 0; i < pods.size(); i++) {
      if (pods.get(i).version().channel().equals(channel)) {
        return Optional.of(pods.remove(i));
      }
    }
    return Optional.empty();
  }

  public void tickUntilAllReady() {
    while (pods.stream().anyMatch(pod -> pod.phase() == Pod.Phase.STARTING)) {
      pods.forEach(Pod::tick);
    }
  }

  public void tickOnce() {
    pods.forEach(Pod::tick);
  }

  public List<Pod> pods() {
    return List.copyOf(pods);
  }

  public long readyCount(String channel) {
    return pods.stream()
        .filter(pod -> pod.version().channel().equals(channel) && pod.readinessPasses())
        .count();
  }

  public long startingCount(String channel) {
    return pods.stream()
        .filter(pod -> pod.version().channel().equals(channel) && pod.phase() == Pod.Phase.STARTING)
        .count();
  }

  public Optional<AppVersion> anyReadyVersion(String channel) {
    return pods.stream()
        .filter(pod -> pod.version().channel().equals(channel) && pod.readinessPasses())
        .map(Pod::version)
        .findFirst();
  }
}
