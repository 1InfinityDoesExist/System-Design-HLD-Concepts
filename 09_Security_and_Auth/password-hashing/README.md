# password-hashing — salt + slow hash done right

Plain-Java demo of "Password storage done right" from chapter 09.

## What it demonstrates
1. **Per-user salt** — two users with the same password get different stored hashes
   (a precomputed rainbow table matches neither).
2. **Verify** — recompute the hash and **constant-time compare**.
3. **Slow by design** — a live benchmark: SHA-256 (millions/sec) vs PBKDF2 (tens/sec),
   and how long a billion-guess offline campaign takes against each. Salt alone does
   not save a fast hash.
4. **Cost tuning** — per-hash latency as iterations rise; tune to ~100-250 ms.
5. **Pepper** — a vault-held server secret the leaked DB does not contain; the right
   password still fails to verify without it.
6. **Rainbow table** — a precomputed dictionary cracks an unsalted hash instantly;
   a per-user salt makes the precompute worthless.

## Run
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hld.security.password.PasswordDemo
```
`PBKDF2WithHmacSHA256` stands in for bcrypt/argon2 (JDK-only, no external deps);
the security properties demonstrated are identical.
