# 📅 Day 37: Authentication & Authorization (Spring Security RBAC)

## 📋 Task Overview
- **Topic:** `Authentication & Authorization` (`SecurityFilterChain`, `UserDetailsService`, `BCryptPasswordEncoder`, `@PreAuthorize`, CSRF/CORS, custom `401`/`403` JSON)
- **Module / Sprint:** Week 7, Sprint 4 · Module 7
- **Hands-on Task:** Secure Books API with in-DB BCrypt users (`reader`/`USER`, `librarian`/`ADMIN`), URL-based & `@PreAuthorize` rules, and RFC 7807 `401`/`403` JSON responses.
- **Project Task:** Build `auth-service` (`AppUserEntity`, `AuthController`) with Smart Banking roles (`CUSTOMER`, `TELLER`, `ADMIN`) and enforce role-based access across Banking endpoints.
- **Deliverables:** Security config + [day-37-security-rbac.postman_collection.json](./deliverables/day-37-security-rbac.postman_collection.json) + [rbac-verification-report.md](./deliverables/rbac-verification-report.md)
- **Git Commit:** `day-37: authentication-authorization`
- **Done When Criteria:** `Each role gets exactly the access it should`

---

## ⚙️ Build & Verification
```bash
mvn test
mvn spring-boot:run
```
