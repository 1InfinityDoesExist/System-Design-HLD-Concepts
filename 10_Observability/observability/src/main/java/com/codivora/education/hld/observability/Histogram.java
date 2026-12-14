package com.codivora.education.hld.observability;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class Histogram {
  private final double[] bounds;
  private final long[] cumulative;
  private long count;
  private double sum;

  public Histogram(double[] bounds) {
    if (bounds.length == 0) {
      throw new IllegalArgumentException("at least one bucket boundary required");
    }
    this.bounds = bounds.clone();
    this.cumulative = new long[bounds.length];
  }

  public static Histogram latencySeconds() {
    return new Histogram(new double[] {0.01, 0.025, 0.05, 0.1, 0.25, 0.5, 1, 2.5, 5});
  }

  public void observe(double value) {
    IntStream.range(0, bounds.length)
        .filter(i -> value <= bounds[i])
        .forEach(i -> cumulative[i]++);
    count++;
    sum += value;
  }

  public double quantile(double q) {
    if (count == 0) {
      return Double.NaN;
    }
    double rank = q * count;
    long below = 0;
    double lower = 0;
    for (int i = 0; i < bounds.length; i++) {
      if (cumulative[i] >= rank) {
        long inBucket = cumulative[i] - below;
        if (inBucket == 0) {
          return bounds[i];
        }
        double position = (rank - below) / inBucket;
        return lower + position * (bounds[i] - lower);
      }
      below = cumulative[i];
      lower = bounds[i];
    }
    return Double.POSITIVE_INFINITY;
  }

  public boolean quantileOverflowsTopBucket(double q) {
    return q * count > cumulative[bounds.length - 1];
  }

  public double mean() {
    return count == 0 ? Double.NaN : sum / count;
  }

  public long count() {
    return count;
  }

  public double sum() {
    return sum;
  }

  public Histogram mergedWith(Histogram other) {
    if (bounds.length != other.bounds.length) {
      throw new IllegalArgumentException("histograms must share bucket boundaries to merge");
    }
    Histogram merged = new Histogram(bounds);
    IntStream.range(0, bounds.length)
        .forEach(i -> merged.cumulative[i] = cumulative[i] + other.cumulative[i]);
    merged.count = count + other.count;
    merged.sum = sum + other.sum;
    return merged;
  }

  public List<String> bucketLines() {
    List<String> lines =
        IntStream.range(0, bounds.length)
            .mapToObj(
                i -> String.format("le=%-6s cumulativeCount=%d", trim(bounds[i]), cumulative[i]))
            .collect(Collectors.toCollection(ArrayList::new));
    lines.add(String.format("le=+Inf  cumulativeCount=%d", count));
    return lines;
  }

  private static String trim(double value) {
    if (value == Math.floor(value)) {
      return Integer.toString((int) value);
    }
    return Double.toString(value);
  }
}
