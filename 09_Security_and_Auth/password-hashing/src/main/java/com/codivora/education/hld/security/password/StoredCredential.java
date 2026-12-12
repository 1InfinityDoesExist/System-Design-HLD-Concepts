package com.codivora.education.hld.security.password;

public record StoredCredential(String algorithm, int iterations, String saltB64, String hashB64) {
  public StoredCredential {
    if (iterations < 1) {
      throw new IllegalArgumentException("iterations must be positive");
    }
    if (saltB64 == null || saltB64.isBlank() || hashB64 == null || hashB64.isBlank()) {
      throw new IllegalArgumentException("salt and hash must be present");
    }
  }

  public String stored() {
    return algorithm + "$" + iterations + "$" + saltB64 + "$" + hashB64;
  }
}
