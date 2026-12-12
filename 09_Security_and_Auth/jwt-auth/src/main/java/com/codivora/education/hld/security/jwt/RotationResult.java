package com.codivora.education.hld.security.jwt;

import java.util.Optional;

public record RotationResult(Status status, Optional<String> newToken, String detail) {
  public enum Status {
    ROTATED,
    UNKNOWN_TOKEN,
    FAMILY_REVOKED,
    REUSE_DETECTED
  }

  public static RotationResult rotated(String newToken) {
    return new RotationResult(Status.ROTATED, Optional.of(newToken), "old token consumed");
  }

  public static RotationResult failure(Status status, String detail) {
    return new RotationResult(status, Optional.empty(), detail);
  }
}
