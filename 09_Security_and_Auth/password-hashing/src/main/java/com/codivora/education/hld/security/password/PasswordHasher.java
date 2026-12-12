package com.codivora.education.hld.security.password;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public final class PasswordHasher {
  private static final String ALGORITHM = "PBKDF2-HMAC-SHA256";
  private static final int KEY_BITS = 256;
  private final SecureRandom random = new SecureRandom();
  private final int iterations;
  private final int saltBytes;
  private final Optional<byte[]> pepper;

  public PasswordHasher(int iterations, int saltBytes, Optional<byte[]> pepper) {
    if (iterations < 1 || saltBytes < 8) {
      throw new IllegalArgumentException("iterations>=1 and saltBytes>=8 required");
    }
    this.iterations = iterations;
    this.saltBytes = saltBytes;
    this.pepper = pepper;
  }

  public StoredCredential register(String password) {
    byte[] salt = new byte[saltBytes];
    random.nextBytes(salt);
    byte[] hash = derive(password, salt, iterations);
    return new StoredCredential(ALGORITHM, iterations, encode(salt), encode(hash));
  }

  public boolean verify(String password, StoredCredential credential) {
    byte[] salt = decode(credential.saltB64());
    byte[] expected = decode(credential.hashB64());
    byte[] actual = derive(password, salt, credential.iterations());
    return constantTimeEquals(expected, actual);
  }

  public byte[] derive(String password, byte[] salt, int rounds) {
    char[] material = peppered(password);
    try {
      PBEKeySpec spec = new PBEKeySpec(material, salt, rounds, KEY_BITS);
      SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
      return factory.generateSecret(spec).getEncoded();
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("hashing failed", e);
    }
  }

  private char[] peppered(String password) {
    if (pepper.isEmpty()) {
      return password.toCharArray();
    }
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(pepper.get(), "HmacSHA256"));
      byte[] mixed = mac.doFinal(password.getBytes(StandardCharsets.UTF_8));
      return encode(mixed).toCharArray();
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("pepper application failed", e);
    }
  }

  public static boolean constantTimeEquals(byte[] a, byte[] b) {
    if (a.length != b.length) {
      return false;
    }
    int diff = 0;
    for (int i = 0; i < a.length; i++) {
      diff |= a[i] ^ b[i];
    }
    return diff == 0;
  }

  private static String encode(byte[] bytes) {
    return Base64.getEncoder().withoutPadding().encodeToString(bytes);
  }

  private static byte[] decode(String value) {
    return Base64.getDecoder().decode(value);
  }
}
