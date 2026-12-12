package com.codivora.education.hld.estimation;

public record Workload(
    String name,
    double dau,
    double writesPerDay,
    double readsPerDay,
    double recordBytes,
    double readPayloadBytes,
    double retentionYears,
    double peakFactor,
    double mediaAttachRate,
    double mediaBytes,
    double hotSetFraction) {

  public Workload {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("name is required");
    }
    if (writesPerDay < 0 || readsPerDay < 0) {
      throw new IllegalArgumentException("daily volumes must be non-negative");
    }
    if (peakFactor < 1) {
      throw new IllegalArgumentException("peakFactor must be >= 1");
    }
    if (hotSetFraction <= 0 || hotSetFraction > 1) {
      throw new IllegalArgumentException("hotSetFraction must be in (0, 1]");
    }
  }

  public static Builder named(String name) {
    return new Builder(name);
  }

  public static final class Builder {
    private final String name;
    private double dau;
    private double writesPerDay;
    private double readsPerDay;
    private double recordBytes = 1_000d;
    private double readPayloadBytes = 1_000d;
    private double retentionYears = 1d;
    private double peakFactor = 3d;
    private double mediaAttachRate;
    private double mediaBytes;
    private double hotSetFraction = 0.2d;

    private Builder(String name) {
      this.name = name;
    }

    public Builder dau(double value) {
      this.dau = value;
      return this;
    }

    public Builder perUser(double writesPerUserPerDay, double readsPerUserPerDay) {
      this.writesPerDay = dau * writesPerUserPerDay;
      this.readsPerDay = dau * readsPerUserPerDay;
      return this;
    }

    public Builder writesPerDay(double value) {
      this.writesPerDay = value;
      return this;
    }

    public Builder readsPerDay(double value) {
      this.readsPerDay = value;
      return this;
    }

    public Builder recordBytes(double value) {
      this.recordBytes = value;
      return this;
    }

    public Builder readPayloadBytes(double value) {
      this.readPayloadBytes = value;
      return this;
    }

    public Builder retentionYears(double value) {
      this.retentionYears = value;
      return this;
    }

    public Builder peakFactor(double value) {
      this.peakFactor = value;
      return this;
    }

    public Builder media(double attachRate, double bytesPerItem) {
      this.mediaAttachRate = attachRate;
      this.mediaBytes = bytesPerItem;
      return this;
    }

    public Builder hotSetFraction(double value) {
      this.hotSetFraction = value;
      return this;
    }

    public Workload build() {
      return new Workload(
          name,
          dau,
          writesPerDay,
          readsPerDay,
          recordBytes,
          readPayloadBytes,
          retentionYears,
          peakFactor,
          mediaAttachRate,
          mediaBytes,
          hotSetFraction);
    }
  }
}
