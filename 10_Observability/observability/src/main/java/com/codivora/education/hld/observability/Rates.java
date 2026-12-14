package com.codivora.education.hld.observability;

import java.util.List;
import java.util.stream.IntStream;

public final class Rates {
  private Rates() {}

  public record Sample(long epochSeconds, long counterValue) {}

  public static double perSecond(List<Sample> samples) {
    if (samples.size() < 2) {
      throw new IllegalArgumentException("need at least two scrapes for a rate");
    }
    long increase =
        IntStream.range(1, samples.size())
            .mapToLong(
                i -> {
                  long previous = samples.get(i - 1).counterValue();
                  long current = samples.get(i).counterValue();
                  return current >= previous ? current - previous : current;
                })
            .sum();
    long windowSeconds =
        samples.get(samples.size() - 1).epochSeconds() - samples.get(0).epochSeconds();
    if (windowSeconds <= 0) {
      throw new IllegalArgumentException("window must span time");
    }
    return (double) increase / windowSeconds;
  }
}
