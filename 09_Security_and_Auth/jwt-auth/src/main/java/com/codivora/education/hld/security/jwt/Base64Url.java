package com.codivora.education.hld.security.jwt;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class Base64Url {
  private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
  private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

  private Base64Url() {}

  public static String encode(String text) {
    return ENCODER.encodeToString(text.getBytes(StandardCharsets.UTF_8));
  }

  public static String encode(byte[] bytes) {
    return ENCODER.encodeToString(bytes);
  }

  public static String decodeToString(String encoded) {
    return new String(DECODER.decode(encoded), StandardCharsets.UTF_8);
  }

  public static byte[] decode(String encoded) {
    return DECODER.decode(encoded);
  }
}
