package com.codivora.education.hld.estimation;

public final class Sizes {
  public static final double SECONDS_PER_DAY = 100_000d;
  public static final double DAYS_PER_YEAR = 365d;
  public static final double KB = 1_000d;
  public static final double MB = 1_000_000d;
  public static final double GB = 1_000_000_000d;

  private static final String[] BYTE_UNITS = {"B", "KB", "MB", "GB", "TB", "PB", "EB"};
  private static final String[] COUNT_UNITS = {"", "K", "M", "B", "T"};

  private Sizes() {}

  public static String bytes(double value) {
    return scale(value, BYTE_UNITS);
  }

  public static String count(double value) {
    return scale(value, COUNT_UNITS);
  }

  public static String qps(double value) {
    return count(value) + " QPS";
  }

  public static String millis(long nanos) {
    return String.format("%.2f ms", nanos / 1_000_000d);
  }

  private static String scale(double value, String[] units) {
    if (value <= 0) {
      return "0" + units[0];
    }
    int index = Math.min(units.length - 1, (int) (Math.log10(value) / 3));
    double scaled = value / Math.pow(1_000d, index);
    return String.format("%.1f%s", scaled, units[index]);
  }
}
