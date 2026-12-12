package com.codivora.education.hld.security.jwt;

public final class JwtDemo {
  private static final long NOW = 1_700_000_000L;
  private static final long TTL = 900L;
  private static final String ISSUER = "auth.codivora";
  private static final String AUDIENCE = "api.codivora";

  private JwtDemo() {}

  public static void main(String[] args) {
    HmacSigner signer = new HmacSigner("super-secret-signing-key-32-bytes!");
    JwtCodec codec = new JwtCodec(signer, ISSUER, AUDIENCE);

    anatomy(codec);
    statelessVerify(codec);
    tamperDetection(codec);
    expiry(codec);
    algNoneAttack(codec);
    wrongAudience(codec);
    refreshRotationTripwire();
  }

  private static Claims accessClaims(String role, String aud, long exp) {
    return new Claims("42", role, ISSUER, aud, NOW, exp, "jti-" + exp);
  }

  private static void anatomy(JwtCodec codec) {
    section("1. Anatomy: header.payload.signature, base64url-encoded (NOT encrypted)");
    String token = codec.encode(accessClaims("user", AUDIENCE, NOW + TTL));
    String[] parts = token.split("\\.", -1);
    print("token   = " + token);
    print("header  = " + Base64Url.decodeToString(parts[0]));
    print(
        "payload = " + Base64Url.decodeToString(parts[1]) + "  <- readable by anyone; no secrets");
    print("signature is " + parts[2].length() + " base64url chars of HMAC-SHA256");
  }

  private static void statelessVerify(JwtCodec codec) {
    section("2. Stateless verify: recompute the HMAC, then check exp/iss/aud (no DB call)");
    String token = codec.encode(accessClaims("user", AUDIENCE, NOW + TTL));
    VerificationResult result = codec.verify(token, NOW);
    print("status = " + result.status() + " (" + result.detail() + ")");
    result.claims().ifPresent(c -> print("trusted claims -> sub=" + c.sub() + " role=" + c.role()));
  }

  private static void tamperDetection(JwtCodec codec) {
    section("3. Tamper: escalate role user->admin without the key");
    String token = codec.encode(accessClaims("user", AUDIENCE, NOW + TTL));
    String[] parts = token.split("\\.", -1);
    String forgedPayload =
        Base64Url.decodeToString(parts[1]).replace("\"role\":\"user\"", "\"role\":\"admin\"");
    String forged = parts[0] + "." + Base64Url.encode(forgedPayload) + "." + parts[2];
    VerificationResult result = codec.verify(forged, NOW);
    print("forged payload claims role=admin, keeps the old signature");
    print("status = " + result.status() + " (" + result.detail() + ")");
  }

  private static void expiry(JwtCodec codec) {
    section("4. Expiry: short-lived access token past its exp is rejected");
    String token = codec.encode(accessClaims("user", AUDIENCE, NOW - 1));
    VerificationResult result = codec.verify(token, NOW);
    print("status = " + result.status() + " (" + result.detail() + ")");
    print("this is why access tokens are short (~15min) + refresh tokens carry revocability");
  }

  private static void algNoneAttack(JwtCodec codec) {
    section("5. alg:none attack: attacker sets header alg=none, drops the signature");
    String header = Base64Url.encode("{\"alg\":\"none\",\"typ\":\"JWT\"}");
    String payload = Base64Url.encode(accessClaims("admin", AUDIENCE, NOW + TTL).toJson());
    String forged = header + "." + payload + ".";
    VerificationResult result = codec.verify(forged, NOW);
    print("status = " + result.status() + " (" + result.detail() + ")");
    print("pinning the algorithm server-side also blocks the HS/RS key-confusion swap");
  }

  private static void wrongAudience(JwtCodec codec) {
    section("6. Valid signature, wrong audience: a token minted for another app is refused");
    String token = codec.encode(accessClaims("user", "photos.evil.app", NOW + TTL));
    VerificationResult result = codec.verify(token, NOW);
    print("status = " + result.status() + " (" + result.detail() + ")");
  }

  private static void refreshRotationTripwire() {
    section("7. Refresh-token rotation: single-use tokens turn theft into an alarm");
    RefreshTokenStore store = new RefreshTokenStore();
    String rt0 = store.issueNewFamily("u42");
    print("issued refresh token rt0 to the legit client");

    RotationResult stolen = store.rotate(rt0);
    print("attacker replays stolen rt0 -> " + stolen.status() + " (gets new tokens, undetected)");

    RotationResult legit = store.rotate(rt0);
    print("legit client uses its own rt0 -> " + legit.status());
    print("  detail: " + legit.detail());

    RotationResult attackerNext = store.rotate(stolen.newToken().orElseThrow());
    print(
        "attacker tries its rotated token -> "
            + attackerNext.status()
            + " (the whole chain is dead -> force re-login)");
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
