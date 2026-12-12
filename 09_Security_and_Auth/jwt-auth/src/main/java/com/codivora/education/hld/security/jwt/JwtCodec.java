package com.codivora.education.hld.security.jwt;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JwtCodec {
  private static final String PINNED_ALG = "HS256";
  private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
  private final HmacSigner signer;
  private final String expectedIssuer;
  private final String expectedAudience;

  public JwtCodec(HmacSigner signer, String expectedIssuer, String expectedAudience) {
    this.signer = signer;
    this.expectedIssuer = expectedIssuer;
    this.expectedAudience = expectedAudience;
  }

  public String encode(Claims claims) {
    String signingInput = Base64Url.encode(HEADER_JSON) + "." + Base64Url.encode(claims.toJson());
    String signature = Base64Url.encode(signer.sign(signingInput));
    return signingInput + "." + signature;
  }

  public VerificationResult verify(String token, long nowEpochSeconds) {
    String[] parts = token.split("\\.", -1);
    if (parts.length != 3) {
      return VerificationResult.rejected(
          VerificationResult.Status.MALFORMED, "expected header.payload.signature");
    }
    String alg = headerAlg(parts[0]);
    if (!PINNED_ALG.equals(alg)) {
      return VerificationResult.rejected(
          VerificationResult.Status.ALG_NOT_ALLOWED,
          "header alg='" + alg + "' rejected; server pins " + PINNED_ALG);
    }
    String signingInput = parts[0] + "." + parts[1];
    if (!signer.verify(signingInput, Base64Url.decode(parts[2]))) {
      return VerificationResult.rejected(
          VerificationResult.Status.BAD_SIGNATURE, "recomputed HMAC does not match");
    }
    Claims claims = Claims.fromJson(Base64Url.decodeToString(parts[1]));
    if (claims.exp() <= nowEpochSeconds) {
      return VerificationResult.rejected(
          VerificationResult.Status.EXPIRED, "exp=" + claims.exp() + " now=" + nowEpochSeconds);
    }
    if (!expectedIssuer.equals(claims.iss())) {
      return VerificationResult.rejected(
          VerificationResult.Status.WRONG_ISSUER, "iss=" + claims.iss());
    }
    if (!expectedAudience.equals(claims.aud())) {
      return VerificationResult.rejected(
          VerificationResult.Status.WRONG_AUDIENCE, "aud=" + claims.aud());
    }
    return VerificationResult.valid(claims);
  }

  private static String headerAlg(String encodedHeader) {
    String header = Base64Url.decodeToString(encodedHeader);
    Matcher matcher = Pattern.compile("\"alg\"\\s*:\\s*\"([^\"]*)\"").matcher(header);
    return matcher.find() ? matcher.group(1) : "unknown";
  }
}
