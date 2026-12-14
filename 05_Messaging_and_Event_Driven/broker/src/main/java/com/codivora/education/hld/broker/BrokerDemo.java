package com.codivora.education.hld.broker;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class BrokerDemo {

  private BrokerDemo() {}

  public static void main(String[] args) {
    Topic orders = new Topic("orders", 3);
    orderingByKey(orders);
    consumerGroups(orders);
    atLeastOnce(false);
    atLeastOnce(true);
    replay(orders);
  }

  private static void orderingByKey(Topic orders) {
    System.out.println("=== ORDERING: key -> partition, order guaranteed within a partition ===");
    orders.append("order-42", "created");
    orders.append("order-42", "paid");
    orders.append("order-42", "shipped");
    orders.append("order-7", "created");
    orders.append("order-7", "paid");
    orders.append("order-3", "created");
    orders.append("order-8", "created");
    orders.append("order-8", "paid");
    IntStream.range(0, orders.partitionCount())
        .forEach(p -> System.out.println("  partition " + p + ": " + render(orders.read(p, 0))));
    System.out.println(
        "  order-42 -> partition "
            + orders.partitionFor("order-42")
            + ", order-7 -> partition "
            + orders.partitionFor("order-7")
            + " (per-key order kept; no global order)");
    System.out.println();
  }

  private static void consumerGroups(Topic orders) {
    System.out.println("=== CONSUMER GROUPS: divide within a group, broadcast across groups ===");
    int members = 3;
    System.out.println(
        "group 'order-workers' ("
            + members
            + " members over "
            + orders.partitionCount()
            + " partitions):");
    ConsumerGroup workers = new ConsumerGroup("order-workers", orders);
    IntStream.range(0, orders.partitionCount())
        .forEach(
            p -> {
              int member = p % members;
              List<Record> batch = workers.poll(p);
              workers.commit(p, orders.endOffset(p));
              System.out.println(
                  "  member M" + member + " owns partition " + p + " -> " + render(batch));
            });
    ConsumerGroup analytics = new ConsumerGroup("analytics", orders);
    int total =
        IntStream.range(0, orders.partitionCount()).map(p -> analytics.poll(p).size()).sum();
    System.out.println(
        "group 'analytics' reads the SAME log independently -> "
            + total
            + " records (pub-sub across groups)");
    System.out.println();
  }

  private static void atLeastOnce(boolean idempotent) {
    String label = idempotent ? "IDEMPOTENT consumer" : "NAIVE consumer";
    System.out.println("=== AT-LEAST-ONCE: crash before commit -> redelivery (" + label + ") ===");
    Topic payments = new Topic("payments", 1);
    payments.append("order-42", "settle-A");
    payments.append("order-42", "settle-B");
    payments.append("order-42", "settle-C");

    ConsumerGroup group = new ConsumerGroup("settlement", payments);
    Set<String> processed = new LinkedHashSet<>();
    Map<String, Integer> ledger = new LinkedHashMap<>();

    List<Record> first = group.poll(0);
    apply(first.get(0), processed, ledger, idempotent);
    group.commit(0, first.get(0).offset() + 1);
    apply(first.get(1), processed, ledger, idempotent);
    System.out.println(
        "  CRASH after processing offset "
            + first.get(1).offset()
            + " but before commit (committed="
            + group.committedOffset(0)
            + ")");

    List<Record> redelivered = group.poll(0);
    System.out.println(
        "  restart: re-poll from committed offset -> "
            + render(redelivered)
            + " (offset 1 redelivered)");
    redelivered.forEach(
        record -> {
          apply(record, processed, ledger, idempotent);
          group.commit(0, record.offset() + 1);
        });
    System.out.println(
        "  ledger applications: "
            + ledger
            + (idempotent ? "  -> exactly-once EFFECT" : "  -> settle-B DOUBLE-APPLIED"));
    System.out.println();
  }

  private static void apply(
      Record record, Set<String> processed, Map<String, Integer> ledger, boolean idempotent) {
    if (idempotent && !processed.add(record.messageId())) {
      System.out.println(
          "  dedup: " + record.value() + " (" + record.messageId() + ") already applied -> skip");
      return;
    }
    processed.add(record.messageId());
    ledger.merge(record.value(), 1, Integer::sum);
  }

  private static void replay(Topic orders) {
    System.out.println("=== REPLAY: a brand-new group reads history from offset 0 ===");
    ConsumerGroup audit = new ConsumerGroup("audit", orders);
    int replayed =
        IntStream.range(0, orders.partitionCount()).map(p -> audit.poll(p).size()).sum();
    System.out.println(
        "  group 'audit' replayed "
            + replayed
            + " records (offsets, not deletion -> the log is a rewindable history)");
  }

  private static String render(List<Record> records) {
    return records.stream()
        .map(r -> r.offset() + ":" + r.key() + "=" + r.value())
        .collect(Collectors.joining(", ", "[", "]"));
  }
}
