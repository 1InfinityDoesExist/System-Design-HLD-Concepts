# Security & Auth — runnable examples

Aggregator for chapter 09. Two focused demos of the mechanisms the chapter teaches,
both plain-Java `main()` using only the JDK crypto libraries.

## Modules
- **password-hashing** — salted, deliberately-slow password storage (PBKDF2-HMAC-SHA256
  standing in for bcrypt/argon2), per-user salt, constant-time compare, server-side
  pepper, and live fast-vs-slow throughput + rainbow-table demonstrations.
- **jwt-auth** — HMAC (HS256) JWT sign/verify: anatomy, stateless verification,
  tamper detection, expiry, `alg:none` rejection via algorithm pinning, audience
  checks, and refresh-token rotation as a theft tripwire.

## Build & run
```
mvn -q -o compile
java -cp password-hashing/target/classes com.codivora.education.hld.security.password.PasswordDemo
java -cp jwt-auth/target/classes com.codivora.education.hld.security.jwt.JwtDemo
```
Parent: `spring-boot-starter-parent:3.5.16`, Java 21, groupId `com.codivora.education`.
