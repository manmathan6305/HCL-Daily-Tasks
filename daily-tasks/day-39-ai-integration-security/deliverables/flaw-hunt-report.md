# Day 39: AI Security Flaw Hunt Report (11 Planted Flaws Found & Fixed)

## 1. Flaw Hunt Matrix Across the 3 Trainer AI-Generated Configs
| Config | Flaw ID | Vulnerability Found | Exploit Risk | Hardened Fix Applied |
| :--- | :--- | :--- | :--- | :--- |
| **Config #1** | `FLAW_BROAD_PERMIT_ALL` | `.requestMatchers("/api/**").permitAll()` | Bypasses auth on `/api/v1/admin/**` & `/accounts/**` | Restrict `permitAll()` strictly to `/api/v1/auth/login` & `/actuator/health` |
| **Config #1** | `FLAW_ACTUATOR_EXPOSED` | `.requestMatchers("/actuator/**").permitAll()` | Exposes `/actuator/env`, heap dumps & beans | Lock `/actuator/**` to `hasRole("ADMIN")` |
| **Config #1** | `FLAW_CORS_WILDCARD_CREDENTIALS` | `allowedOrigins("*")` + `allowCredentials(true)` | Allows arbitrary cross-origin credentialed requests | Explicit `http://localhost:3000`/`5173` + `allowCredentials(false)` |
| **Config #1** | `FLAW_CSRF_DISABLED_STATEFUL` | `csrf.disable()` with `SessionCreationPolicy.IF_REQUIRED` | Cross-site request forgery on cookie sessions | Enforce `SessionCreationPolicy.STATELESS` with Bearer JWT |
| **Config #2** | `FLAW_HARDCODED_WEAK_SECRET` | `SECRET = "secret123"` (< 256 bits) | Offline brute-force key recovery | Externalized `${JWT_SECRET}` + startup `>= 32 bytes` check |
| **Config #2** | `FLAW_NO_JWT_EXPIRATION` | No `expiration` set on JWT | Stolen token valid forever | Enforce `5-minute` (`300000 ms`) TTL + non-null `exp` check |
| **Config #2** | `FLAW_TOKEN_IN_LOGS` | `log.info("Validating token: {}", token)` | Log aggregation leaks live Bearer credentials | Never log raw tokens, passwords, or secrets |
| **Config #2** | `FLAW_MISSING_TOKEN_TYPE` | No `type` claim (`ACCESS` vs `REFRESH`) | Refresh token accepted as API Bearer token | Enforce `type = ACCESS` on API filter |
| **Config #3** | `FLAW_PLAINTEXT_PASSWORD_ENCODER` | `NoOpPasswordEncoder.getInstance()` | DB dump leaks plaintext passwords | Use `BCryptPasswordEncoder` |
| **Config #3** | `FLAW_MISSING_ENABLE_METHOD_SECURITY` | `@EnableMethodSecurity` omitted | All `@PreAuthorize` checks silently ignored | Enable `@EnableMethodSecurity` on `HardenedSecurityConfig` |
| **Config #3** | `FLAW_MISSING_OWNERSHIP_IDOR` | `@PreAuthorize("hasRole('CUSTOMER')")` only | `CUST001` can read/debit `CUST002` (`ACC10002`) | Add `@ownership.canAccessAccount(#accountNumber, authentication)` |

---

## 2. Automated Verification
Verified in `FlawHuntAndHardenedSecurityTest`:
- `SecurityFlawScanner` detects all **11/11** planted flaws across `FlawedConfig1`, `FlawedConfig2`, and `FlawedConfig3`.
- Hardened config enforces `BCrypt`, `5-min` JWT expiry, `type=ACCESS` isolation, `ADMIN`-only `/actuator/env` & `/api/v1/admin/**`, and blocks IDOR (`CUST001 -> ACC10002` returns `403`).
