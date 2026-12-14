package com.codivora.education.hld.framework.scoping;

import java.util.List;

public final class RequirementsScopingDemo {

  private RequirementsScopingDemo() {}

  public static void main(String[] args) {
    System.out.println("=== STEP 1: REQUIREMENTS & SCOPING (Design WhatsApp) ===");
    System.out.println();

    System.out.println("Functional scope, decided OUT LOUD:");
    List<ScopeDecision> scope =
        List.of(
            new ScopeDecision("1-1 text messaging", true, "the core product"),
            new ScopeDecision("delivery status (sent/delivered/read)", true, "defining behaviour"),
            new ScopeDecision(
                "group chat", false, "cut to fit 45 min; fan-out is a later deep-dive"),
            new ScopeDecision("voice/video calls", false, "separate media pipeline, out of scope"));
    scope.forEach(
        d ->
            System.out.println(
                "  ["
                    + (d.inScope() ? "IN " : "OUT")
                    + "] "
                    + d.feature()
                    + " -- "
                    + d.rationale()));
    System.out.println();

    System.out.println("Non-functional requirements, written AS NUMBERS:");
    NonFunctionalRequirements nfr =
        new NonFunctionalRequirements(
            500_000_000L, 1_000_000L, 1, 200, 99.99, true, 36_000_000_000_000L, 100);
    System.out.println("  DAU            : " + nfr.dau());
    System.out.println("  peak QPS       : " + nfr.peakQps());
    System.out.println("  read:write     : " + nfr.readsPerWrite() + ":1");
    System.out.println("  p99 latency    : " + nfr.p99LatencyMs() + " ms");
    System.out.println(
        "  availability   : "
            + nfr.availabilityPercent()
            + "%  (downtime "
            + nfr.downtimePerYear()
            + "/yr)");
    System.out.println(
        "  durability     : " + (nfr.durable() ? "messages never lost" : "best effort"));
    System.out.println("  avg payload    : " + nfr.avgPayloadBytes() + " bytes");
    System.out.println();

    DefiningRequirement defining =
        new DefiningRequirement(
            "durable, ordered delivery (a message is never silently lost)",
            "deep-dive: the delivery/ack + offline-queue path");
    System.out.println("DEFINING requirement (names the problem's species):");
    System.out.println("  " + defining.property());
    System.out.println("  -> " + defining.deepDiveTarget());
    System.out.println();

    System.out.println("=== STEP 5b: BUILDING-BLOCKS PALETTE (symptom -> component) ===");
    List<Symptom> observed =
        List.of(
            Symptom.MULTIPLE_SERVERS,
            Symptom.READS_DOMINATE,
            Symptom.HOT_KEYS,
            Symptom.STATIC_MEDIA_GLOBAL,
            Symptom.DEFERRABLE_WORK,
            Symptom.SPIKY_TRAFFIC,
            Symptom.DURABLE_TRUTH,
            Symptom.READS_OUTGROW_NODE,
            Symptom.DATA_EXCEEDS_NODE,
            Symptom.WRITES_EXCEED_NODE);
    System.out.println("observed symptoms:");
    observed.forEach(s -> System.out.println("  - " + s.description()));
    System.out.println("recommended blocks (deduped, each justified by its trigger):");
    Palette.recommend(observed)
        .forEach(
            s ->
                System.out.println(
                    "  + " + s.block().label() + "  <= trigger: " + s.block().trigger()));
    System.out.println();

    System.out.println("=== STEP 7: TRADE-OFFS, PRICED (CAP under a partition) ===");
    List<TradeoffChoice> tradeoffs =
        List.of(
            new TradeoffChoice(
                "consistency vs availability (message send)",
                "C: refuse send during partition",
                "A: accept + reconcile later",
                "A (availability)",
                "a queued message reconciled in seconds beats a failed send"),
            new TradeoffChoice(
                "consistency vs availability (payment ledger)",
                "C: reject write during partition",
                "A: accept possibly-stale balance",
                "C (consistency)",
                "showing a wrong balance is unacceptable even for a moment"));
    tradeoffs.forEach(
        t -> {
          System.out.println("  axis: " + t.axis());
          System.out.println("    A) " + t.optionA());
          System.out.println("    B) " + t.optionB());
          System.out.println("    chosen: " + t.chosen() + " -- because " + t.because());
        });
    System.out.println();
    System.out.println("Same engineer, opposite CAP choice, each justified by THIS system's need.");
  }
}
