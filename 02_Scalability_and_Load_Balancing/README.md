# 02 · Scalability & Load Balancing — runnable demo

- **load-balancer** — round-robin, least-connections, weighted, and consistent-hash
  strategies over a shared request stream, plus a mod-N vs hash-ring remap comparison.

## Build & run
```
mvn -q -o compile
java -cp load-balancer/target/classes com.codivora.education.hld.lb.LoadBalancerDemo
```
