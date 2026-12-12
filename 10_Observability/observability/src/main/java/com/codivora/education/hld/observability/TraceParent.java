package com.codivora.education.hld.observability;

public record TraceParent(String version, String traceId, String parentId, String flags) {
  public TraceParent {
    if (traceId.length() != 32 || parentId.length() != 16) {
      throw new IllegalArgumentException("traceId must be 32 hex chars and parentId 16 hex chars");
    }
  }

  public static TraceParent start(String traceId, String rootSpanId) {
    return new TraceParent("00", traceId, rootSpanId, "01");
  }

  public static TraceParent parse(String header) {
    String[] parts = header.split("-");
    if (parts.length != 4) {
      throw new IllegalArgumentException("malformed traceparent: " + header);
    }
    return new TraceParent(parts[0], parts[1], parts[2], parts[3]);
  }

  public TraceParent forDownstreamCall(String callerSpanId) {
    return new TraceParent(version, traceId, callerSpanId, flags);
  }

  public boolean sampled() {
    return (Integer.parseInt(flags, 16) & 1) == 1;
  }

  public String header() {
    return version + "-" + traceId + "-" + parentId + "-" + flags;
  }
}
