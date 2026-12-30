# AI-USAGE.md — Reviewing `SecurityFilterChain` Suggestions with Copilot (`day-39`)

**Project:** Smart Banking & Financial Ledger (`SecurityFilterChain` + `JwtService` + `@PreAuthorize`)  
**Module / Sprint:** Week 7 · Sprint 4 · Module 7

---

## Copilot Security Review Suggestions Evaluated (`5` Verified)

| # | Copilot Suggestion on `SecurityFilterChain` | Decision | Verification & Reasoning |
| :-: | :--- | :---: | :--- |
| **1** | Add `Content-Security-Policy: default-src 'self'` header and keep `SessionCreationPolicy.STATELESS` | **Accepted** | Applied in `HardenedSecurityConfig`; prevents framing/script injection and avoids session cookies |
| **2** | Permit `/actuator/**` so monitoring probes don't fail auth | **Rejected** | Exposes `/actuator/env` & `/actuator/metrics` unauthenticated; restricted `permitAll()` strictly to `/actuator/health` and required `ROLE_ADMIN` for `/actuator/**` |
| **3** | Use `allowedOrigins("*")` during local UI testing | **Rejected** | Overly permissive CORS; explicitly whitelisted `http://localhost:3000` and `http://localhost:5173` with `allowCredentials(false)` |
| **4** | Reject JWTs missing `exp` claim or carrying `type=REFRESH` in the Bearer filter | **Accepted** | Implemented in `HardenedJwtService.parseAndValidateAccessToken`; verified by test (refresh token -> `401`) |
| **5** | Add startup assertion checking decoded `JWT_SECRET` length >= 256 bits | **Accepted** | Implemented in `HardenedJwtService` constructor (`keyBytes.length < 32` fails fast at startup) |
