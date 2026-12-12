package com.codivora.education.hld.framework.estimator;

final class Humanize {

  private Humanize() {}

  static String count(double n) {
    if (n >= 1_000_000_000d) return trim(n / 1_000_000_000d) + "B";
    if (n >= 1_000_000d) return trim(n / 1_000_000d) + "M";
    if (n >= 1_000d) return trim(n / 1_000d) + "K";
    return trim(n);
  }

  static String bytes(double b) {
    if (b >= 1_000_000_000_000_000d) return trim(b / 1_000_000_000_000_000d) + " PB";
    if (b >= 1_000_000_000_000d) return trim(b / 1_000_000_000_000d) + " TB";
    if (b >= 1_000_000_000d) return trim(b / 1_000_000_000d) + " GB";
    if (b >= 1_000_000d) return trim(b / 1_000_000d) + " MB";
    if (b >= 1_000d) return trim(b / 1_000d) + " KB";
    return trim(b) + " B";
  }

  static String perSecond(double n) {
    return count(n) + "/s";
  }

  private static String trim(double v) {
    if (v == Math.floor(v) && !Double.isInfinite(v)) return String.valueOf((long) v);
    return String.format("%.1f", v);
  }
}
