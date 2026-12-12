package com.codivora.education.hld.distributed.clocks;

import java.util.List;
import java.util.TreeSet;

public final class VectorClockDemo {
  private VectorClockDemo() {}

  public static void main(String[] args) {
    wallClocksLie();
    lamportHidesConcurrency();
    vectorClocksDetectConcurrency();
    dynamoCartConflict();
  }

  private static void wallClocksLie() {
    section("1. Wall clocks lie: a bigger timestamp does not prove a later event");
    long aWall = 1000;
    long bWall = 990;
    print("A does an event at wall=" + aWall + "ms, then messages B");
    print("B (clock 20ms behind) receives and does its event at wall=" + bWall + "ms");
    print("ordering by wall time -> B(" + bWall + ") < A(" + aWall + ") => 'B before A' (WRONG)");
    print("B was actually caused by A -> never order cross-node events by wall time");
  }

  private static void lamportHidesConcurrency() {
    section("2. Lamport clocks: consistent order, but concurrency is invisible");
    LamportClock a = new LamportClock();
    LamportClock b = new LamportClock();
    LamportClock c = new LamportClock();
    long aEvent = a.tick();
    long bAfterMsg = b.onReceive(aEvent);
    long bEvent = b.tick();
    long cEvent = c.tick();
    print(
        "A event LC="
            + aEvent
            + " -> message -> B onReceive LC="
            + bAfterMsg
            + " -> B event LC="
            + bEvent);
    print("C's independent event LC=" + cEvent);
    print(
        "LC(C)="
            + cEvent
            + " < LC(B)="
            + bEvent
            + " suggests C->B, but they are concurrent - Lamport cannot tell");
  }

  private static void vectorClocksDetectConcurrency() {
    section("3. Vector clocks: detect causal vs concurrent, not guess");
    List<String> nodes = List.of("A", "B", "C");
    VectorClock a = new VectorClock(nodes);
    a.tick("A");
    VectorClock aSnapshot = a.copy();
    print("A event -> " + a);

    VectorClock b = new VectorClock(nodes);
    b.mergeFrom(aSnapshot, "B");
    print("A -> message -> B merges -> " + b);
    b.tick("B");
    print("B event -> " + b);

    VectorClock c = new VectorClock(nodes);
    c.tick("C");
    print("C independent event -> " + c);

    print("compare B" + b + " vs C" + c + " -> " + b.compareTo(c) + " (detected, not guessed)");
    print("compare A" + aSnapshot + " vs B" + b + " -> " + aSnapshot.compareTo(b) + " (causal)");
  }

  private static void dynamoCartConflict() {
    section("4. Dynamo cart: concurrent writes -> merge siblings, never silently drop (LWW)");
    List<String> replicas = List.of("r1", "r2");
    VectorClock base = new VectorClock(replicas);

    VectorClock write1 = base.copy();
    write1.tick("r1");
    TreeSet<String> cart1 = new TreeSet<>(List.of("book", "milk"));

    VectorClock write2 = base.copy();
    write2.tick("r2");
    TreeSet<String> cart2 = new TreeSet<>(List.of("book", "eggs"));

    print("r1 adds milk -> " + write1 + " cart=" + cart1);
    print("r2 adds eggs -> " + write2 + " cart=" + cart2);
    print("vector compare -> " + write1.compareTo(write2) + " (a conflict, not a sequence)");

    TreeSet<String> merged = new TreeSet<>(cart1);
    merged.addAll(cart2);
    print("VECTOR merge (union siblings) -> cart=" + merged + " (nothing lost)");

    long r1Wall = 1000;
    long r2Wall = 1002;
    TreeSet<String> lww = r2Wall > r1Wall ? cart2 : cart1;
    TreeSet<String> dropped = new TreeSet<>(r2Wall > r1Wall ? cart1 : cart2);
    dropped.removeAll(lww);
    print(
        "LWW (r2 wall "
            + r2Wall
            + " > r1 wall "
            + r1Wall
            + ") -> cart="
            + lww
            + " silently dropped "
            + dropped);
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
