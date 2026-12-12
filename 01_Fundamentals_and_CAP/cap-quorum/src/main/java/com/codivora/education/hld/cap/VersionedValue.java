package com.codivora.education.hld.cap;

record VersionedValue(String value, long version) {

  static final VersionedValue ABSENT = new VersionedValue("(none)", 0);

  boolean newerThan(VersionedValue other) {
    return version > other.version;
  }
}
