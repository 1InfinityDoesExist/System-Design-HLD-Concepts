# jwt-auth — HMAC JWT sign/verify + refresh rotation

Plain-Java demo of "JWT anatomy" and "refresh-token rotation" from chapter 09.

## What it demonstrates
1. **Anatomy** — `header.payload.signature`, base64url-encoded (NOT encrypted): the
   payload is public, so no secrets belong in it.
2. **Stateless verify** — recompute the HMAC-SHA256, then check `exp/iss/aud`, no DB call.
3. **Tamper detection** — escalating `role` in the payload breaks the signature.
4. **Expiry** — a token past `exp` is rejected (why access tokens are short-lived).
5. **`alg:none` attack** — the server pins `HS256`, so a stripped-signature token is
   rejected (pinning also blocks the HS/RS key-confusion swap).
6. **Audience check** — a validly-signed token minted for another app is refused.
7. **Refresh-token rotation** — single-use tokens: a replayed consumed token is a
   collision that revokes the whole token family (theft becomes a detectable alarm).

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.security.jwt.JwtDemo
```
Uses HS256 (symmetric) with JDK `javax.crypto.Mac`; claims are serialized as minimal
JSON to stay dependency-free. RS256 is the multi-service variant (private key signs,
public key verifies).
