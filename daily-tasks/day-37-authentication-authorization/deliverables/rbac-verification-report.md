# Day 37: Authentication & Authorization Verification Report

## 1. Automated Security Integration Tests (`mvn -B -o test`)
- **`SecurityRbacIntegrationTest`**: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
  - **In-DB BCrypt Users & 401 JSON**: Verifies `app_users` stores salted `$2` BCrypt hashes; unauthenticated and wrong-password requests return `401 Unauthorized` RFC 7807 `ProblemDetail` JSON.
  - **Books API RBAC**: `USER` (`reader`) can `GET /api/v1/books` (`200 OK`) and gets `403 Forbidden` JSON on `POST` / `DELETE`; `ADMIN` (`librarian`) succeeds (`201 Created`, `204 No Content`).
  - **Smart Banking RBAC**:
    - `CUSTOMER` (`ananya.rao`) can read `/api/v1/customers/CUST001/accounts` (`200 OK`) and receives `403 Forbidden` on `GET /api/v1/accounts` and `/api/v1/admin/audit-summary`.
    - `TELLER` (`teller.kiran`) can read `GET /api/v1/accounts` (`200 OK`) and receives `403 Forbidden` on `DELETE /api/v1/accounts/ACC10002`.
    - `ADMIN` (`bank.admin`) accesses `/api/v1/admin/audit-summary` (`200 OK`) and creates users via `POST /api/v1/auth/users` (`201 Created`).
