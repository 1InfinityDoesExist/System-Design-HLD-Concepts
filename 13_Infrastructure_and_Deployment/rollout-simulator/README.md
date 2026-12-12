# rollout-simulator — rolling / blue-green / canary

Plain-Java simulation of chapter 13's release strategies and traffic-shift mechanics.

## What it demonstrates
1. **Rolling** — pods are replaced a few at a time; the LB weight drifts
   0% -> 20% -> ... -> 100% (two versions live at once; a STARTING pod gets no traffic
   until its readiness probe passes).
2. **Blue-green** — a full v2 environment beside v1; smoke-test green, then an atomic
   0% -> 100% LB flip; rollback is an instant flip back (blue never left).
3. **Canary (bad v2)** — v2 gets 5% of traffic; the automated metric gate compares it
   to the concurrent v1 baseline, sees ~42% errors, and rolls back — blast radius ~5%.
4. **Canary (healthy v2)** — the gate promotes 5% -> 25% -> 50% -> 100% as each step
   stays within the baseline.
5. **Health checks** — readiness failure withholds traffic (no restart); liveness
   failure restarts the container.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.infra.RolloutSimulatorDemo
```
A seeded RNG drives simulated request outcomes so the metric gate is deterministic.
