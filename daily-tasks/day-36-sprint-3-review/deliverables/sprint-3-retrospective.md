# Sprint 3 Retrospective (Module 6 Consolidation)

## 1. What Went Well
- **Incremental Layering Worked**: Splitting REST design (Day 27), CRUD + negotiation (Days 28–29), Bean Validation + `ProblemDetail` (Day 30), OpenAPI (Day 31), and JPA + Flyway (Days 32–33) before consolidation (Day 35) kept each PR small and testable.
- **Automated Verification Caught Real Bugs Early**:
  - Integration tests caught Spring Boot's `ProblemDetailsExceptionHandler` precedence shadowing `GlobalExceptionHandler` (resolved with `@Order(Ordered.HIGHEST_PRECEDENCE)`).
  - `validate_openapi.py` caught 3 endpoints missing `@ApiResponses` error declarations in Service 1.
  - Hibernate `Statistics` confirmed zero N+1 queries on paginated lists.

## 2. What to Improve
- **Serialize `Page` via DTOs from Day 1**: Always enable `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)` immediately when introducing `Pageable` endpoints so `PageImpl` stability warnings never appear.
- **Security Readiness**: Service 1 currently permits all requests without authentication, authorization roles, or ownership checks (IDOR protection) — priority #1 for Sprint 4.

## 3. Concrete Action Items for Sprint 4
| Action | Owner | Target Day |
| :--- | :--- | :---: |
| Add Spring Security 6 RBAC + BCrypt DB users + custom 401/403 JSON responses | Backend Track | Day 37 |
| Implement stateless JWT login, 5-min access token, refresh rotation & logout revocation | Backend Track | Day 38 |
| Enforce `@PreAuthorize` ownership checks (zero IDOR) & run AI Security Flaw Hunt | Backend Track | Days 38–39 |
