# 📅 Day 38: JWT Authentication & Anti-IDOR

## 📋 Task Overview
- **Topic:** `JWT Authentication` (`Header/Payload/Signature`, `OncePerRequestFilter`, `5-min` access + refresh rotation, logout revocation, anti-IDOR)
- **Module / Sprint:** Week 7, Sprint 4 · Module 7
- **Hands-on Task:** Implement `/api/v1/auth/login`, `/api/v1/auth/refresh`, `/api/v1/auth/logout` with `JwtAuthenticationFilter`, 5-min access token expiry, refresh rotation, and rejection of tampered/expired/revoked tokens.
- **Project Task:** Add JWT endpoints to Smart Banking `auth-service` and enforce `@PreAuthorize("@ownership...")` checks across `/accounts/{accountNumber}`, `/customers/{customerId}/accounts`, and `/transfers` (zero IDOR).
- **Deliverables:** [auth-flow-sequence-diagram.md](./deliverables/auth-flow-sequence-diagram.md) + [day-38-jwt-auth.postman_collection.json](./deliverables/day-38-jwt-auth.postman_collection.json) + [jwt-verification-report.md](./deliverables/jwt-verification-report.md)
- **Git Commit:** `day-38: jwt-authentication`
- **Done When Criteria:** `Tampered/expired tokens rejected; refresh works`

---

## ⚙️ Build & Verification
```bash
mvn test
mvn spring-boot:run
```
