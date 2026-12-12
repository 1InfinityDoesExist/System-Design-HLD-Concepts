package com.codivora.education.hld.security.jwt;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class HmacSigner {
  private final byte[] key;

  public HmacSigner(String key) {
    if (key == null || key.length() < 16) {
      throw new IllegalArgumentException("HMAC key must be at least 16 chars");
    }
    this.key = key.getBytes(StandardCharsets.UTF_8);
  }

  public byte[] sign(String signingInput) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(key, "HmacSHA256"));
      return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("HMAC signing failed", e);
    }
  }

  public boolean verify(String signingInput, byte[] presentedSignature) {
    return MessageDigest.isEqual(sign(signingInput), presentedSignature);
  }
}
