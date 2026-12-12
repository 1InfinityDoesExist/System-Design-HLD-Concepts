package com.codivora.education.hld.distributed.consensus;

import java.util.List;

public final class ConsensusDemo {
  private ConsensusDemo() {}

  public static void main(String[] args) {
    quorumOverlap();
    whyOddClusters();
    raftElectionAndFailover();
    fencingTokens();
  }

  private static void quorumOverlap() {
    section("1. Quorum W+R>N: the read set and write set are forced to overlap");
    ReplicaSet replicas = new ReplicaSet(3, "v1");
    List<Integer> writeSet = List.of(0, 1);
    List<Integer> readSet = List.of(1, 2);
    replicas.write(writeSet, "v2", 2);
    ReplicaSet.VersionedValue fresh = replicas.read(readSet);
    print("N=3, write v2 to nodes " + writeSet + " (W=2), read from nodes " + readSet + " (R=2)");
    print("W+R = 4 > 3 -> sets intersect at node 1 -> read returns " + fresh.value() + " (fresh)");

    ReplicaSet weak = new ReplicaSet(3, "v1");
    weak.write(List.of(0, 1), "v2", 2);
    weak.write(List.of(0), "v3", 3);
    ReplicaSet.VersionedValue stale = weak.read(List.of(2));
    print(
        "W=1,R=1: write v3 to {0}, read from {2} -> " + stale.value() + " (stale; 1+1 is not > 3)");
  }

  private static void whyOddClusters() {
    section("2. Why odd clusters: majority = floor(N/2)+1, and two majorities intersect");
    for (int n : new int[] {3, 4, 5}) {
      int majority = n / 2 + 1;
      int tolerates = n - majority;
      print(
          String.format(
              "N=%d -> majority=%d, tolerates %d failure(s)%s",
              n, majority, tolerates, n == 4 ? "  (same as N=3 - the 4th node buys nothing)" : ""));
    }
  }

  private static void raftElectionAndFailover() {
    section("3. Raft: commit-on-majority, then failover keeps every committed entry");
    RaftCluster cluster = new RaftCluster(List.of("A", "B", "C", "D", "E"), 4);
    cluster.appointLeader("A");
    print("term 4: A is leader (majority = " + cluster.majority() + " of 5)");

    RaftCluster.CommitOutcome commit = cluster.leaderReplicate("A", "x=7", List.of("B", "C", "D"));
    print(
        "client x=7 -> replicated to "
            + commit.holders()
            + " = "
            + commit.replicas()
            + " of 5 -> committed="
            + commit.committed()
            + " (E lags)");

    cluster.crash("A");
    print("A crashes; heartbeats stop");

    RaftCluster.ElectionOutcome dWins = cluster.startElection("D");
    print(
        "D holds x=7, starts election -> "
            + dWins.detail()
            + " ("
            + dWins.votes()
            + "/"
            + "5 votes, majority "
            + dWins.majority()
            + ")");

    RaftCluster.ElectionOutcome eFails = cluster.startElection("E");
    print(
        "laggard E (missing x=7) starts election -> won=" + eFails.won() + ": " + eFails.detail());
    print("Leader Completeness: only a node holding the committed entry can gather a majority");
  }

  private static void fencingTokens() {
    section("4. Split-brain defense: fencing tokens reject a paused-then-resumed old leader");
    FencedResource resource = new FencedResource();
    boolean a1 = resource.write(5, "A:balance=100");
    print("leader A (token 5) writes -> accepted=" + a1 + ", value=" + resource.value());
    print("A pauses (GC freeze) and loses its lease; cluster elects B with token 6");
    boolean b1 = resource.write(6, "B:balance=120");
    print("leader B (token 6) writes -> accepted=" + b1 + ", value=" + resource.value());
    boolean aZombie = resource.write(5, "A:balance=999");
    print(
        "A resumes, still thinks it leads, writes with token 5 -> accepted="
            + aZombie
            + " (rejected: "
            + 5
            + " < highest "
            + resource.highestTokenSeen()
            + ")");
    print("final value = " + resource.value() + " (the zombie write never landed)");
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
