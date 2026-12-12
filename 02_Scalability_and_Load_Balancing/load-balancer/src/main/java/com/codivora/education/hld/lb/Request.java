package com.codivora.education.hld.lb;

record Request(String clientKey, int cost) {

  Request {
    if (clientKey == null || clientKey.isBlank())
      throw new IllegalArgumentException("key required");
    if (cost <= 0) throw new IllegalArgumentException("cost must be positive");
  }
}
