package com.codivora.education.hld.cap;

import java.util.Set;

public final class CapQuorumDemo {

  private CapQuorumDemo() {}

  public static void main(String[] args) {
    quorumOverlap();
    partitionChoice();
  }

  private static void quorumOverlap() {
    System.out.println("=== QUORUM DIAL: W + R > N forces read/write overlap (N=3) ===");
    System.out.println("write set = first W nodes, read set = last R nodes.");
    System.out.println("pigeonhole: if W+R>N the two sets must share a node -> read sees latest.");
    System.out.println();
    demoConfig("balanced  ", 2, 2);
    demoConfig("read-fast ", 3, 1);
    demoConfig("fastest/AP", 1, 1);

    System.out.println("Fix for the stale W1/R1 case: async read-repair converges all replicas.");
    QuorumCluster c = new QuorumCluster(3);
    c.writeToSet("balance", "300", c.nodeRange(0, 1));
    long repaired = c.readRepair("balance");
    ReadOutcome after = c.readFromSet("balance", c.nodeRange(2, 1));
    System.out.println(
        "  after read-repair (v"
            + repaired
            + "), read R=1 from node 2 -> "
            + after.value()
            + " (stale="
            + after.stale()
            + ")");
    System.out.println();
  }

  private static void demoConfig(String label, int w, int r) {
    QuorumCluster c = new QuorumCluster(3);
    long version = c.writeToSet("balance", "300", c.nodeRange(0, w));
    ReadOutcome read = c.readFromSet("balance", c.nodeRange(c.n() - r, r));
    boolean overlap = (w + r) > c.n();
    System.out.println(
        "  W="
            + w
            + " R="
            + r
            + " (W+R="
            + (w + r)
            + " vs N="
            + c.n()
            + ") "
            + label
            + " overlap="
            + overlap
            + " -> wrote v"
            + version
            + ", read '"
            + read.value()
            + "' v"
            + read.version()
            + " stale="
            + read.stale());
  }

  private static void partitionChoice() {
    System.out.println("=== PARTITION: the C-vs-A choice, only during the split (N=3) ===");
    QuorumCluster c = new QuorumCluster(3);
    Set<Integer> whole = Set.of(0, 1, 2);
    c.writeQuorum("balance", "500", 2, Posture.CP, whole);
    System.out.println("healthy: balance=500 replicated to all 3 nodes.");
    System.out.println();

    Set<Integer> majority = Set.of(0, 1);
    Set<Integer> minority = Set.of(2);
    System.out.println("PARTITION link dies: majority {0,1} | minority {2}.");
    WriteOutcome w = c.writeQuorum("balance", "300", 2, Posture.CP, majority);
    System.out.println(
        "  write balance=300 on majority (W=2): " + describe(w) + " -> node 2 never learns it.");
    System.out.println();

    System.out.println("read from the MINORITY side {2}, R=2:");
    QuorumCluster cp = freshPartitioned();
    ReadOutcome cpRead = cp.readQuorum("balance", 2, Posture.CP, minority);
    System.out.println(
        "  CP posture -> " + describe(cpRead) + "  (consistent: refuses rather than answer wrong)");
    QuorumCluster ap = freshPartitioned();
    ReadOutcome apRead = ap.readQuorum("balance", 2, Posture.AP, minority);
    System.out.println(
        "  AP posture -> "
            + describe(apRead)
            + "  (available: answers, but STALE — the AP invoice is reconciliation)");
    System.out.println();

    System.out.println("read from the MAJORITY side {0,1}, R=2:");
    ReadOutcome majRead = ap.readQuorum("balance", 2, Posture.AP, majority);
    System.out.println("  -> " + describe(majRead) + "  (fresh on the side that took the write)");
    System.out.println();

    System.out.println("HEAL + reconcile (read-repair / hinted handoff):");
    long repaired = ap.readRepair("balance");
    ReadOutcome healed = ap.readQuorum("balance", 1, Posture.AP, minority);
    System.out.println(
        "  node 2 catches up to v"
            + repaired
            + "; read R=1 from {2} -> "
            + healed.value()
            + " stale="
            + healed.stale());
  }

  private static QuorumCluster freshPartitioned() {
    QuorumCluster c = new QuorumCluster(3);
    c.writeQuorum("balance", "500", 2, Posture.CP, Set.of(0, 1, 2));
    c.writeQuorum("balance", "300", 2, Posture.CP, Set.of(0, 1));
    return c;
  }

  private static String describe(WriteOutcome w) {
    if (w.refused()) return "REFUSED (acks " + w.acks() + "/" + w.required() + ", unavailable)";
    return "OK v" + w.version() + " (acks " + w.acks() + "/" + w.required() + ")";
  }

  private static String describe(ReadOutcome r) {
    if (r.refused())
      return "REFUSED (replies " + r.replies() + "/" + r.required() + ", unavailable)";
    return "'"
        + r.value()
        + "' v"
        + r.version()
        + " stale="
        + r.stale()
        + " (replies "
        + r.replies()
        + "/"
        + r.required()
        + ")";
  }
}
