package com.codivora.education.hld.observability;

public final class Gauge {
  private final String name;
  private double value;

  public Gauge(String name) {
    this.name = name;
  }

  public void set(double value) {
    this.value = value;
  }

  public void inc(double delta) {
    this.value += delta;
  }

  public void dec(double delta) {
    this.value -= delta;
  }

  public double value() {
    return value;
  }

  public String name() {
    return name;
  }
}
