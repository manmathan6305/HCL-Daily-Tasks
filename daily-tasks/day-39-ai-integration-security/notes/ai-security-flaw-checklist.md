# AI Security Review Checklist (Spring Security & JWT)

1. **No Over-Broad `permitAll()`**: Only `/api/v1/auth/login`, `/api/v1/auth/refresh`, and `/actuator/health` (plus Swagger UI in dev) should be public. Never `/api/**` or `/actuator/**`.
2. **CSRF Matches Session Policy**: Only disable CSRF when `SessionCreationPolicy.STATELESS` is active with Bearer headers (never with cookie sessions).
3. **CORS Strictness**: Never pair `allowedOrigins("*")` with `allowCredentials(true)`.
4. **Key Strength & Externalization**: Never hardcode `"secret123"` in source; enforce `>= 256-bit` Base64 keys via environment configuration.
5. **JWT Claims & Expiry**: Require `exp` (short TTL like 5 min), verify `type` (`ACCESS` vs `REFRESH`), and enforce revocation on logout.
6. **Zero Secret/Token Logging**: Never log `Authorization` headers, raw JWTs, or plaintext passwords.
7. **Hashing & Method Security**: Always use `BCryptPasswordEncoder` (never `NoOpPasswordEncoder`), enable `@EnableMethodSecurity`, and enforce object-level ownership (`@ownership`) to prevent IDOR.
