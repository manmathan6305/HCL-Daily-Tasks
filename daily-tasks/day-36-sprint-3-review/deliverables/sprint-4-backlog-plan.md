# Updated Backlog & Sprint 4 Plan (Module 7: Spring Security & JWT)

## 1. Sprint 3 Backlog Status (All Done)
| Story ID | Title | Status | Deliverable |
| :--- | :--- | :---: | :--- |
| **S3-01** | Spring Core DI, Profiles & Actuator Skeleton | Done | `day-25`, `day-26` |
| **S3-02** | REST Design + Books & Accounts CRUD + JSON/XML + PATCH | Done | `day-27`, `day-28`, `day-29` |
| **S3-03** | Bean Validation, Custom Validators & RFC 7807 `ProblemDetail` | Done | `day-30` |
| **S3-04** | OpenAPI 3.0 / Swagger UI & Spec Validation | Done | `day-31` |
| **S3-05** | Spring Data JPA, Flyway, `JOIN FETCH` & `@Transactional`/`@Version` | Done | `day-32`, `day-33` |
| **S3-06** | AI-Generated Loans Module 2 & Consolidated Service 1 | Done | `day-34`, `day-35` |

---

## 2. Sprint 4 Plan (Security, Testing & Capstone Readiness)
| Story ID | Sprint 4 Story | Acceptance Criteria | Target Day |
| :--- | :--- | :--- | :---: |
| **S4-01** | Role-Based Access Control (`USER`/`ADMIN`, `CUSTOMER`/`TELLER`/`ADMIN`) + `BCrypt` | `SecurityFilterChain`, `@PreAuthorize`, custom 401/403 `ProblemDetail` JSON | **Day 37** |
| **S4-02** | Stateless JWT AuthN (`/auth/login`, `/auth/refresh`, `/auth/logout`) + Revocation | 5-min access token expiry, refresh works, tampered/revoked rejected | **Day 38** |
| **S4-03** | Ownership / Anti-IDOR Enforcement | `CUSTOMER` blocked (`403`) from accessing another customer's accounts/transfers | **Day 38** |
| **S4-04** | AI Security Config Audit & Flaw Hunt | Identify & fix all planted flaws (`permitAll`, weak keys, token logging, IDOR) | **Day 39** |
