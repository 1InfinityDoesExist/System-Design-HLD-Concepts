package com.codivora.education.hld.observability;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class SpanCollector {
  private final List<Span> spans = new ArrayList<>();

  public void report(Span span) {
    spans.add(span);
  }

  public List<String> distinctTraceIds() {
    List<String> ids = new ArrayList<>();
    for (Span span : spans) {
      if (!ids.contains(span.traceId())) {
        ids.add(span.traceId());
      }
    }
    return ids;
  }

  public List<String> waterfall(String traceId) {
    List<Span> trace = forTrace(traceId);
    List<String> lines = new ArrayList<>();
    Optional<Span> root = trace.stream().filter(Span::isRoot).findFirst();
    root.ifPresent(span -> appendWaterfall(span, trace, 0, lines));
    return lines;
  }

  public Optional<Span> slowestSelfHop(String traceId) {
    return forTrace(traceId).stream().max(Comparator.comparingLong(this::selfTime));
  }

  private long selfTime(Span span) {
    long childTime = 0;
    for (Span candidate : spans) {
      if (span.spanId().equals(candidate.parentSpanId())) {
        childTime += candidate.durationMs();
      }
    }
    return span.durationMs() - childTime;
  }

  private void appendWaterfall(Span span, List<Span> trace, int depth, List<String> lines) {
    String indent = "  ".repeat(depth);
    lines.add(
        String.format(
            "%s%s:%s  %dms  [%s]",
            indent, span.service(), span.operation(), span.durationMs(), span.status()));
    trace.stream()
        .filter(child -> span.spanId().equals(child.parentSpanId()))
        .sorted(Comparator.comparingLong(Span::startMs))
        .forEach(child -> appendWaterfall(child, trace, depth + 1, lines));
  }

  private List<Span> forTrace(String traceId) {
    return spans.stream().filter(span -> span.traceId().equals(traceId)).toList();
  }
}
