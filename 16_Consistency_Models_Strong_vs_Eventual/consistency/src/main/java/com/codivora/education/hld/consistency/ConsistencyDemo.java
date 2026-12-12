package com.codivora.education.hld.consistency;

public final class ConsistencyDemo {
  private ConsistencyDemo() {}

  public static void main(String[] args) {
    System.out.println(
        "=== A. Strong: N=3 W=2 R=2  (W+R=4 > 3 -> read set overlaps write set) ===");
    QuorumStore strong = new QuorumStore(3, 2, 2);
    strong.write("x", "v1");
    strong.write("x", "v2");
    print("read x", strong.read("x"));
    System.out.println("  strong=" + strong.strong() + " -> the read is guaranteed to see v2");

    System.out.println("\n=== B. Eventual: N=3 W=1 R=1  (W+R=2 <= 3 -> stale-read window) ===");
    QuorumStore eventual = new QuorumStore(3, 1, 1);
    eventual.seedAll("x", "v1");
    eventual.write("x", "v2");
    print("read x (R3 never received v2)", eventual.read("x"));
    print("read-your-writes (route to R1, the write side)", eventual.readYourWrites("x"));
    System.out.println("  strong=" + eventual.strong() + " -> the default read can be stale");

    System.out.println("\n=== C. Read-repair: N=3 W=2 R=2, replica R3 lags then heals ===");
    QuorumStore repair = new QuorumStore(3, 2, 2);
    repair.seedAll("x", "v1");
    repair.write("x", "v2");
    print(
        "read+repair (R2,R3): returns latest and heals the stale replica",
        repair.readWithRepair("x"));
    print("subsequent read (R2,R3)", repair.read("x"));
  }

  private static void print(String label, ReadResult result) {
    VersionedValue value = result.value();
    String shown = value == null ? "<none>" : value.value() + " (version " + value.version() + ")";
    System.out.println("  " + label + " from " + result.replicas() + " -> " + shown);
  }
}
