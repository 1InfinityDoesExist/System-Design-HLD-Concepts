package com.codivora.education.hld.security.jwt;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class RefreshTokenStore {
  private final SecureRandom random = new SecureRandom();
  private final Map<String, String> tokenToFamily = new HashMap<>();
  private final Set<String> consumed = new HashSet<>();
  private final Set<String> revokedFamilies = new HashSet<>();
  private int familyCounter = 0;

  public String issueNewFamily(String userId) {
    String family = userId + "-fam-" + (++familyCounter);
    String token = mint();
    tokenToFamily.put(token, family);
    return token;
  }

  public RotationResult rotate(String token) {
    String family = tokenToFamily.get(token);
    if (family == null) {
      return RotationResult.failure(RotationResult.Status.UNKNOWN_TOKEN, "no such token");
    }
    if (revokedFamilies.contains(family)) {
      return RotationResult.failure(
          RotationResult.Status.FAMILY_REVOKED, "family " + family + " already revoked");
    }
    if (consumed.contains(token)) {
      revokedFamilies.add(family);
      return RotationResult.failure(
          RotationResult.Status.REUSE_DETECTED,
          "consumed token replayed -> revoked entire family " + family);
    }
    consumed.add(token);
    String next = mint();
    tokenToFamily.put(next, family);
    return RotationResult.rotated(next);
  }

  public boolean isFamilyRevoked(String token) {
    String family = tokenToFamily.get(token);
    return family != null && revokedFamilies.contains(family);
  }

  private String mint() {
    byte[] bytes = new byte[12];
    random.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }
}
