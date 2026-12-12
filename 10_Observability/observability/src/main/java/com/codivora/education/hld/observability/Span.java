package com.codivora.education.hld.observability;

public record Span(
    String traceId,
    String spanId,
    String parentSpanId,
    String service,
    String operation,
    long startMs,
    long durationMs,
    String status) {

  public boolean isRoot() {
    return parentSpanId == null || parentSpanId.isEmpty();
  }
}
