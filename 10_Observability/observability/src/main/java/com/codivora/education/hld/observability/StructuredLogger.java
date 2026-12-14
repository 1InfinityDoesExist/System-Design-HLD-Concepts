package com.codivora.education.hld.observability;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class StructuredLogger {
  public enum Level {
    DEBUG,
    INFO,
    WARN,
    ERROR
  }

  public record LogLine(Level level, String service, String traceId, String json) {}

  private final List<LogLine> emitted = new ArrayList<>();

  public void log(
      Level level,
      String service,
      String traceId,
      String spanId,
      String message,
      Map<String, String> fields) {
    Map<String, String> ordered = new LinkedHashMap<>();
    ordered.put("level", level.name());
    ordered.put("service", service);
    ordered.put("trace_id", traceId);
    ordered.put("span_id", spanId);
    ordered.put("msg", message);
    ordered.putAll(fields);
    emitted.add(new LogLine(level, service, traceId, toJson(ordered)));
  }

  public List<LogLine> all() {
    return List.copyOf(emitted);
  }

  public List<LogLine> filterByTrace(String traceId) {
    return emitted.stream().filter(line -> line.traceId().equals(traceId)).toList();
  }

  private static String toJson(Map<String, String> fields) {
    return fields.entrySet().stream()
        .map(entry -> "\"" + entry.getKey() + "\":\"" + entry.getValue() + "\"")
        .collect(Collectors.joining(",", "{", "}"));
  }
}
