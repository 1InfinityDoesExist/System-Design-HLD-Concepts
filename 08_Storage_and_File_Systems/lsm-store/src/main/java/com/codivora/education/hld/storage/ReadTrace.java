package com.codivora.education.hld.storage;

import java.util.Optional;

public record ReadTrace(
    String key,
    Optional<String> value,
    boolean hitMemTable,
    int sstablesConsulted,
    int bloomSkips,
    int diskBlockReads,
    int bloomFalsePositives) {

  public String describe() {
    String outcome = value.map(v -> "found '" + v + "'").orElse("not found");
    String source = hitMemTable ? "memtable" : "sstables";
    return String.format(
        "GET %-6s -> %-16s [source=%s, sstablesConsulted=%d, bloomSkips=%d, diskReads=%d, "
            + "bloomFalsePositives=%d]",
        key, outcome, source, sstablesConsulted, bloomSkips, diskBlockReads, bloomFalsePositives);
  }
}
