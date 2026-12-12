package com.codivora.education.hld.storage;

public record Row(String key, String value, boolean tombstone) {
  public Row {
    if (key == null || key.isBlank()) {
      throw new IllegalArgumentException("key must not be blank");
    }
    if (!tombstone && value == null) {
      throw new IllegalArgumentException("live row must carry a value");
    }
  }

  public static Row live(String key, String value) {
    return new Row(key, value, false);
  }

  public static Row tombstone(String key) {
    return new Row(key, null, true);
  }
}
