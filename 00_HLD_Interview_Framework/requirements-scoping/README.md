# requirements-scoping

Models HLD step 1 (Requirements & Scoping) plus the building-blocks palette and
priced trade-offs. Demonstrates the moves the framework grades: cut scope out loud,
write NFRs as numbers, name the defining requirement, add a component only on a
trigger, and price every trade-off.

## Mechanism
- `ScopeDecision` — each feature marked IN/OUT with a spoken rationale.
- `NonFunctionalRequirements` — the eight numbers (DAU, peak QPS, read:write, p99,
  availability, durability, storage/yr, payload); `downtimePerYear()` converts the
  nines to real downtime (99.99% -> ~52 min/yr).
- `DefiningRequirement` — the one property that aims the deep-dive.
- `Symptom` -> `BuildingBlock` — the seven-part palette; `Palette.recommend` dedupes
  blocks and keeps the first symptom that triggered each, so every box is justified.
- `TradeoffChoice` — name the axis, price both ends, pick for THIS system (two
  opposite CAP calls: chat picks A, payments pick C).

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.framework.scoping.RequirementsScopingDemo
```
