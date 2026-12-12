package com.codivora.education.hld.distributed.consensus;

import java.util.ArrayList;
import java.util.List;

public final class RaftNode {
  public enum Role {
    FOLLOWER,
    CANDIDATE,
    LEADER
  }

  private final String id;
  private Role role = Role.FOLLOWER;
  private int term;
  private final List<String> log = new ArrayList<>();

  public RaftNode(String id, int term) {
    this.id = id;
    this.term = term;
  }

  public String id() {
    return id;
  }

  public Role role() {
    return role;
  }

  public void setRole(Role role) {
    this.role = role;
  }

  public int term() {
    return term;
  }

  public void setTerm(int term) {
    this.term = term;
  }

  public List<String> log() {
    return log;
  }

  public boolean hasEntry(String entry) {
    return log.contains(entry);
  }

  public void append(String entry) {
    log.add(entry);
  }
}
