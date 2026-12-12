package com.codivora.education.hld.lb;

record Server(String id, int weight) {

  Server {
    if (id == null || id.isBlank()) throw new IllegalArgumentException("id required");
    if (weight <= 0) throw new IllegalArgumentException("weight must be positive");
  }
}
