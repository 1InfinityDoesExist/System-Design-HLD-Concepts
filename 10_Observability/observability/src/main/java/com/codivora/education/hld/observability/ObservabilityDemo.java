package com.codivora.education.hld.observability;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public final class ObservabilityDemo {
  private ObservabilityDemo() {}

  public static void main(String[] args) {
    metricTypes();
    percentilesVersusAverage();
    histogramInternals();
    mergeAcrossHosts();
    counterRateWithReset();
    traceIdPropagation();
    tailLatencyCompounding();
  }

  private static void metricTypes() {
    section("1. Three metric shapes: counter (only up), gauge (up+down), histogram");
    Counter requests = new Counter("http_requests_total");
    requests.inc();
    requests.inc(39);
    Gauge queueDepth = new Gauge("thread_pool_queue_depth");
    queueDepth.set(3);
    queueDepth.inc(5);
    queueDepth.dec(2);
    print("counter " + requests.name() + " = " + requests.value() + " (monotonic)");
    print("gauge   " + queueDepth.name() + " = " + queueDepth.value() + " (saturation signal)");
    print("histogram buckets a latency distribution so p50/p95/p99 are readable (next)");
  }

  private static void percentilesVersusAverage() {
    section("2. The average is a liar: read p50/p95/p99 from a histogram, not the mean");
    Histogram latency = Histogram.latencySeconds();
    IntStream.range(0, 98).forEach(i -> latency.observe(0.020));
    latency.observe(5.0);
    latency.observe(5.0);
    print("100 requests: 98 at 20ms + 2 at 5000ms");
    print(String.format("mean  = %s  <- looks healthy, hides the tail", ms(latency.mean())));
    print(String.format("p50   = %s (typical user)", ms(latency.quantile(0.50))));
    print(String.format("p95   = %s (unhappy tail begins)", ms(latency.quantile(0.95))));
    print(String.format("p99   = %s (the angry 2%% is now visible)", ms(latency.quantile(0.99))));
  }

  private static void histogramInternals() {
    section("3. Inside the histogram: cumulative le buckets, _count/_sum, p99 is an ESTIMATE");
    Histogram latency = Histogram.latencySeconds();
    IntStream.range(0, 98).forEach(i -> latency.observe(0.020));
    latency.observe(5.0);
    latency.observe(5.0);
    latency.bucketLines().forEach(ObservabilityDemo::print);
    print(String.format("_count=%d  _sum=%.3fs", latency.count(), latency.sum()));
    print(
        String.format(
            "p99 target rank = 0.99 x %d = %.1f -> lands in bucket (2.5s, 5s]",
            latency.count(), 0.99 * latency.count()));
    print(
        String.format(
            "true slow value = 5000ms, interpolated p99 = %s -> the estimate error is the bucket width",
            ms(latency.quantile(0.99))));
    print("fix: put fine-grained buckets right around your SLO threshold");
  }

  private static void mergeAcrossHosts() {
    section("4. You cannot average p99s across hosts: merge the histograms, then take p99");
    Histogram hostA = Histogram.latencySeconds();
    IntStream.range(0, 50).forEach(i -> hostA.observe(0.020));
    Histogram hostB = Histogram.latencySeconds();
    IntStream.range(0, 48).forEach(i -> hostB.observe(0.020));
    hostB.observe(5.0);
    hostB.observe(5.0);
    double avgOfP99s = (hostA.quantile(0.99) + hostB.quantile(0.99)) / 2;
    double mergedP99 = hostA.mergedWith(hostB).quantile(0.99);
    print(
        String.format(
            "host A p99 = %s, host B p99 = %s",
            ms(hostA.quantile(0.99)), ms(hostB.quantile(0.99))));
    print(String.format("WRONG: average of the two p99s = %s", ms(avgOfP99s)));
    print(
        String.format(
            "RIGHT: merge buckets then p99   = %s (counters are summable)", ms(mergedP99)));
  }

  private static void counterRateWithReset() {
    section("5. Read a counter through rate(): per-second, and reset-aware across a restart");
    List<Rates.Sample> requests =
        List.of(
            new Rates.Sample(0, 100),
            new Rates.Sample(15, 140),
            new Rates.Sample(30, 180),
            new Rates.Sample(45, 0),
            new Rates.Sample(60, 45),
            new Rates.Sample(75, 95));
    List<Rates.Sample> errors = List.of(new Rates.Sample(0, 4), new Rates.Sample(75, 13));
    double naive =
        (requests.get(requests.size() - 1).counterValue() - requests.get(0).counterValue()) / 75.0;
    print("scrapes: 100,140,180, [pod restart] 0,45,95 over 75s");
    print(
        String.format(
            "naive (last-first)/window = %.3f/s  <- fake negative dip on the restart", naive));
    print(String.format("rate() reset-aware        = %.3f req/s", Rates.perSecond(requests)));
    double errorRatio = Rates.perSecond(errors) / Rates.perSecond(requests);
    print(
        String.format(
            "error ratio = rate(errors)/rate(requests) = %.2f%% (ratio of two rates, never raw totals)",
            100 * errorRatio));
  }

  private static void traceIdPropagation() {
    section("6. Trace-id propagation (W3C traceparent) + structured logs joined by one id");
    SpanCollector collector = new SpanCollector();
    StructuredLogger logger = new StructuredLogger();

    String traceId = Ids.traceId();
    String gatewaySpan = Ids.spanId();
    TraceParent atGateway = TraceParent.start(traceId, gatewaySpan);
    logger.log(
        StructuredLogger.Level.INFO,
        "gateway",
        traceId,
        gatewaySpan,
        "checkout received",
        Map.of("path", "/checkout"));
    print("gateway mints trace -> " + atGateway.header());

    TraceParent toOrders = atGateway;
    String ordersSpan = Ids.spanId();
    TraceParent atOrders = TraceParent.parse(toOrders.header());
    logger.log(
        StructuredLogger.Level.INFO,
        "orders",
        atOrders.traceId(),
        ordersSpan,
        "reserve inventory",
        Map.of("items", "3"));
    print(
        "orders keeps trace, new span parent="
            + atOrders.parentId()
            + " -> "
            + atOrders.forDownstreamCall(ordersSpan).header());

    TraceParent toPayment = atOrders.forDownstreamCall(ordersSpan);
    String paymentSpan = Ids.spanId();
    TraceParent atPayment = TraceParent.parse(toPayment.header());
    logger.log(
        StructuredLogger.Level.ERROR,
        "payment",
        atPayment.traceId(),
        paymentSpan,
        "db connection pool exhausted",
        Map.of("pool", "0/20", "wait_ms", "1700"));
    print("payment keeps trace, new span parent=" + atPayment.parentId());

    collector.report(
        new Span(traceId, gatewaySpan, "", "gateway", "POST /checkout", 0, 2100, "OK"));
    collector.report(
        new Span(traceId, ordersSpan, gatewaySpan, "orders", "reserve", 5, 1900, "OK"));
    collector.report(
        new Span(traceId, paymentSpan, ordersSpan, "payment", "charge", 45, 1800, "ERROR"));

    print("waterfall (spans stitched by traceId, linked by parentSpanId):");
    collector.waterfall(traceId).forEach(line -> print("  " + line));
    collector
        .slowestSelfHop(traceId)
        .ifPresent(
            span ->
                print(
                    "bottleneck self-time hop = "
                        + span.service()
                        + ":"
                        + span.operation()
                        + " ("
                        + span.durationMs()
                        + "ms) -> open its logs for THIS trace:"));
    logger.filterByTrace(traceId).stream()
        .filter(line -> line.level() == StructuredLogger.Level.ERROR)
        .forEach(line -> print("  " + line.json()));

    brokenPropagation(collector);
  }

  private static void brokenPropagation(SpanCollector collector) {
    print("break propagation: a hop that forgets the header starts a NEW trace ->");
    String orphanTrace = Ids.traceId();
    collector.report(new Span(orphanTrace, Ids.spanId(), "", "payment", "charge", 0, 1800, "OK"));
    print(
        "collector now sees "
            + collector.distinctTraceIds().size()
            + " trace ids for one request -> the tree splits, the story goes dark there");
  }

  private static void tailLatencyCompounding() {
    section("7. Tail latency compounds across fan-out calls");
    int fanOut = 10;
    double perCallGood = 0.99;
    double allFast = Math.pow(perCallGood, fanOut);
    print(
        String.format(
            "a page calling %d services each at p99=100ms: P(all fast) = 0.99^%d = %.3f",
            fanOut, fanOut, allFast));
    print(
        String.format(
            "P(at least one slow) = %.1f%% -> every extra hop drags the tail toward the user",
            100 * (1 - allFast)));
  }

  private static String ms(double seconds) {
    return String.format("%.0fms", seconds * 1000);
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
