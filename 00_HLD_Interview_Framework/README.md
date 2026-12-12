# 00 · HLD Interview Framework — runnable demos

Two focused, plain-Java demos of the framework's setup phase.

- **capacity-estimator** — back-of-envelope estimation (QPS, storage, bandwidth,
  cache), every number ending in a design conclusion.
- **requirements-scoping** — scope decisions, NFRs as numbers, the defining
  requirement, the building-blocks palette (symptom -> component), and priced
  CAP trade-offs.

## Build all
```
mvn -q -o compile
```

## Run
```
java -cp capacity-estimator/target/classes \
  com.codivora.education.hld.framework.estimator.CapacityEstimatorDemo
java -cp requirements-scoping/target/classes \
  com.codivora.education.hld.framework.scoping.RequirementsScopingDemo
```
