package com.codivora.education.hld.infra;

import java.util.List;
import java.util.OptionalDouble;
import java.util.Random;

public final class RolloutSimulatorDemo {
  private static final int FLEET = 5;
  private static final int WARMUP = 2;
  private static final int REQUESTS = 4000;

  private final TrafficRouter router = new TrafficRouter(new Random(7));
  private final MetricGate gate = new MetricGate(0.05, 0.02);

  private RolloutSimulatorDemo() {}

  public static void main(String[] args) {
    RolloutSimulatorDemo demo = new RolloutSimulatorDemo();
    demo.rolling();
    demo.blueGreen();
    demo.canaryBad();
    demo.canaryGood();
    demo.healthChecks();
  }

  private void rolling() {
    section("1. Rolling update: replace pods a few at a time (two versions live at once)");
    Fleet fleet = readyFleet(AppVersion.v1(), FLEET);
    print("start: v1 ready=" + fleet.readyCount("v1") + ", LB weight v2 = 0%");
    for (int step = 1; step <= FLEET; step++) {
      fleet.retireOne("v1");
      fleet.launch(AppVersion.healthyV2(), 1);
      if (step == 1) {
        TrafficRouter.RouteResult starting = router.route(fleet, OptionalDouble.empty(), REQUESTS);
        print(
            "  new v2 pod STARTING (readiness pending) -> it took "
                + starting.v2().requests()
                + " requests until the probe passed");
      }
      fleet.tickUntilAllReady();
      TrafficRouter.RouteResult r = router.route(fleet, OptionalDouble.empty(), REQUESTS);
      print(
          String.format(
              "step %d: v1 ready=%d v2 ready=%d -> LB weight v2 = %.0f%%",
              step, fleet.readyCount("v1"), fleet.readyCount("v2"), 100 * r.weightV2()));
    }
    print(
        "done: 100% v2. rollback would be a re-roll (both schemas must stay compatible mid-roll)");
  }

  private void blueGreen() {
    section("2. Blue-green: full v2 beside v1, atomic LB flip, instant rollback");
    Fleet fleet = readyFleet(AppVersion.v1(), FLEET);
    fleet.launch(AppVersion.healthyV2(), FLEET);
    print("green (v2) env stood up beside blue (v1): v2 starting=" + fleet.startingCount("v2"));
    fleet.tickUntilAllReady();

    TrafficRouter.RouteResult smoke = router.route(fleet, OptionalDouble.of(1.0), REQUESTS);
    TrafficRouter.RouteResult baseline = router.route(fleet, OptionalDouble.of(0.0), REQUESTS);
    MetricGate.Decision decision = gate.evaluate(smoke.v2(), baseline.v1());
    print(
        "test green before traffic -> "
            + smoke.v2().describe()
            + "; gate promote="
            + decision.promote());

    TrafficRouter.RouteResult flipped = router.route(fleet, OptionalDouble.of(1.0), REQUESTS);
    print(
        String.format("atomic flip 0%% -> 100%% v2; live now %.0f%% v2", 100 * flipped.weightV2()));
    TrafficRouter.RouteResult rolledBack = router.route(fleet, OptionalDouble.of(0.0), REQUESTS);
    print(
        String.format(
            "rollback = flip the LB back to blue (%.0f%% v2) in seconds - blue never left",
            100 * rolledBack.weightV2()));
  }

  private void canaryBad() {
    section("3. Canary catches a bad v2: the automated metric gate rolls back at 5%");
    Fleet fleet = readyFleet(AppVersion.v1(), FLEET);
    fleet.launch(AppVersion.badV2(), 1);
    fleet.tickUntilAllReady();
    TrafficRouter.RouteResult r = router.route(fleet, OptionalDouble.of(0.05), REQUESTS);
    print("canary at 5%: " + r.v2().describe() + " | baseline " + r.v1().describe());
    MetricGate.Decision decision = gate.evaluate(r.v2(), r.v1());
    print("gate decision -> promote=" + decision.promote() + " (" + decision.reason() + ")");
    fleet.retireOne("v2");
    print(
        "ROLLBACK: v2 weight set to 0. blast radius was ~5% for one window, not 100% for an hour");
  }

  private void canaryGood() {
    section("4. Canary promotes a healthy v2: ramp 5% -> 25% -> 50% -> 100% on green metrics");
    Fleet fleet = readyFleet(AppVersion.v1(), FLEET);
    fleet.launch(AppVersion.healthyV2(), FLEET);
    fleet.tickUntilAllReady();
    for (double weight : List.of(0.05, 0.25, 0.50, 1.00)) {
      TrafficRouter.RouteResult r = router.route(fleet, OptionalDouble.of(weight), REQUESTS);
      MetricGate.Decision decision = gate.evaluate(r.v2(), r.v1());
      print(
          String.format(
              "weight %3.0f%% -> %s | gate promote=%b",
              100 * weight, r.v2().describe(), decision.promote()));
    }
    print("healthy at every step -> v2 earns 100%; a regression at any step sets the weight to 0");
  }

  private void healthChecks() {
    section("5. Health checks: readiness withholds traffic, liveness restarts");
    Fleet fleet = readyFleet(AppVersion.v1(), 3);
    fleet.launch(AppVersion.v1(), 1);
    Pod warming = fleet.pods().get(fleet.pods().size() - 1);
    print(
        "a warming pod: phase="
            + warming.phase()
            + " readiness="
            + warming.readinessPasses()
            + " liveness="
            + warming.livenessPasses()
            + " -> held out of the LB, NOT restarted");
    fleet.tickUntilAllReady();
    print("warm-up done: phase=" + warming.phase() + " -> rejoins the Service endpoints");

    Pod victim = fleet.pods().get(0);
    victim.crash();
    print(
        "a crashed pod: phase="
            + victim.phase()
            + " liveness="
            + victim.livenessPasses()
            + " -> liveness FAIL -> restart the container");
    victim.restart();
    fleet.tickUntilAllReady();
    print("after restart: phase=" + victim.phase() + " -> ready and serving again");
  }

  private Fleet readyFleet(AppVersion version, int count) {
    Fleet fleet = new Fleet(WARMUP);
    fleet.launch(version, count);
    fleet.tickUntilAllReady();
    return fleet;
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
