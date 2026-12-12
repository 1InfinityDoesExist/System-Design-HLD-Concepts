package com.codivora.education.hld.security.jwt;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record Claims(
    String sub, String role, String iss, String aud, long iat, long exp, String jti) {

  public String toJson() {
    return String.format(
        "{\"sub\":\"%s\",\"role\":\"%s\",\"iss\":\"%s\",\"aud\":\"%s\","
            + "\"iat\":%d,\"exp\":%d,\"jti\":\"%s\"}",
        sub, role, iss, aud, iat, exp, jti);
  }

  public static Claims fromJson(String json) {
    return new Claims(
        text(json, "sub"),
        text(json, "role"),
        text(json, "iss"),
        text(json, "aud"),
        number(json, "iat"),
        number(json, "exp"),
        text(json, "jti"));
  }

  private static String text(String json, String field) {
    Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
    if (!matcher.find()) {
      throw new IllegalArgumentException("missing claim: " + field);
    }
    return matcher.group(1);
  }

  private static long number(String json, String field) {
    Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*(\\d+)").matcher(json);
    if (!matcher.find()) {
      throw new IllegalArgumentException("missing claim: " + field);
    }
    return Long.parseLong(matcher.group(1));
  }
}
