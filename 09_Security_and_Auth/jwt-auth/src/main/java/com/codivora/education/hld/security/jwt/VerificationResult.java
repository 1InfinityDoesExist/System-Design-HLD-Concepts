package com.codivora.education.hld.security.jwt;

import java.util.Optional;

public record VerificationResult(Status status, Optional<Claims> claims, String detail) {
  public enum Status {
    VALID,
    MALFORMED,
    ALG_NOT_ALLOWED,
    BAD_SIGNATURE,
    EXPIRED,
    WRONG_ISSUER,
    WRONG_AUDIENCE
  }

  public static VerificationResult valid(Claims claims) {
    return new VerificationResult(Status.VALID, Optional.of(claims), "signature ok, claims ok");
  }

  public static VerificationResult rejected(Status status, String detail) {
    return new VerificationResult(status, Optional.empty(), detail);
  }

  public boolean isValid() {
    return status == Status.VALID;
  }
}
