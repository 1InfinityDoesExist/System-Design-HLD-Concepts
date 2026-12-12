# Infrastructure & Deployment — runnable examples

Aggregator for chapter 13. One module: a deployment rollout simulator.

## Module
- **rollout-simulator** — rolling / blue-green / canary releases over a simulated pod
  fleet, with readiness/liveness health checks and an automated metric gate that
  promotes a healthy v2 and rolls back a bad one at a 5% canary.

## Build & run
```
mvn -q -o compile
cd rollout-simulator && java -cp target/classes com.codivora.education.hld.infra.RolloutSimulatorDemo
```
Parent: `spring-boot-starter-parent:3.5.16`, Java 21, groupId `com.codivora.education`.
