package com.codivora.education.hld.databases.sharding;

import java.util.HashMap;
import java.util.Map;

final class LeaderFollowerStore {

  private final Map<String, String> leader = new HashMap<>();
  private final Map<String, String> follower = new HashMap<>();
  private final Map<String, String> pending = new HashMap<>();

  void write(String key, String value) {
    leader.put(key, value);
    pending.put(key, value);
  }

  void replicate() {
    follower.putAll(pending);
    pending.clear();
  }

  String readLeader(String key) {
    return leader.getOrDefault(key, "(none)");
  }

  String readFollower(String key) {
    return follower.getOrDefault(key, "(none)");
  }
}
