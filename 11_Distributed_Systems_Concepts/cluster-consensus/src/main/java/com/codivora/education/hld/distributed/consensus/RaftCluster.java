package com.codivora.education.hld.distributed.consensus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RaftCluster {
  public record ElectionOutcome(boolean won, int votes, int majority, String detail) {}

  public record CommitOutcome(
      boolean committed, int replicas, int majority, List<String> holders) {}

  private final Map<String, RaftNode> nodes = new LinkedHashMap<>();
  private final Map<String, Boolean> alive = new LinkedHashMap<>();

  public RaftCluster(List<String> ids, int startTerm) {
    ids.forEach(
        id -> {
          nodes.put(id, new RaftNode(id, startTerm));
          alive.put(id, true);
        });
  }

  public int majority() {
    return nodes.size() / 2 + 1;
  }

  public RaftNode node(String id) {
    return nodes.get(id);
  }

  public void appointLeader(String id) {
    nodes.get(id).setRole(RaftNode.Role.LEADER);
  }

  public CommitOutcome leaderReplicate(String leaderId, String entry, List<String> followers) {
    RaftNode leader = nodes.get(leaderId);
    leader.append(entry);
    followers.stream()
        .filter(alive::get)
        .forEach(follower -> nodes.get(follower).append(entry));
    List<String> holders =
        nodes.values().stream().filter(node -> node.hasEntry(entry)).map(RaftNode::id).toList();
    boolean committed = holders.size() >= majority();
    return new CommitOutcome(committed, holders.size(), majority(), holders);
  }

  public void crash(String id) {
    alive.put(id, false);
    nodes.get(id).setRole(RaftNode.Role.FOLLOWER);
  }

  public ElectionOutcome startElection(String candidateId) {
    RaftNode candidate = nodes.get(candidateId);
    int newTerm = highestAliveTerm() + 1;
    candidate.setTerm(newTerm);
    candidate.setRole(RaftNode.Role.CANDIDATE);
    List<RaftNode> grantingVoters =
        nodes.values().stream()
            .filter(voter -> !voter.id().equals(candidateId) && alive.get(voter.id()))
            .filter(voter -> candidate.log().size() >= voter.log().size())
            .toList();
    grantingVoters.forEach(
        voter -> {
          voter.setTerm(newTerm);
          voter.setRole(RaftNode.Role.FOLLOWER);
        });
    int votes = 1 + grantingVoters.size();
    boolean won = votes >= majority();
    if (won) {
      candidate.setRole(RaftNode.Role.LEADER);
    }
    String detail =
        won
            ? candidateId + " leads term " + newTerm
            : candidateId + " rejected (log not up-to-date with a majority)";
    return new ElectionOutcome(won, votes, majority(), detail);
  }

  private int highestAliveTerm() {
    return nodes.values().stream()
        .filter(node -> alive.get(node.id()))
        .mapToInt(RaftNode::term)
        .max()
        .orElse(0);
  }
}
