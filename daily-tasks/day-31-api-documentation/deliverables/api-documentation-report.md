# Day 31: OpenAPI 3.0 / Swagger API Documentation Report

## 1. Automated Verification (`mvn -B -o test`)
- **`OpenApiDocumentationTest`**: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
  - Verifies `/v3/api-docs` returns `200 OK` with OpenAPI `3.0.1` metadata, 4 domain tags (`Books`, `Smart Banking - Accounts`, `Smart Banking - Customers`, `Smart Banking - Transfers`), request/response `@Schema` definitions, and documented error responses (`400`, `404`, `409`, `422`).
  - Verifies `/swagger-ui.html` redirects (`3xx`) to `/swagger-ui/index.html` and renders `Swagger UI` (`200 OK`).
  - Exports the live OpenAPI JSON contract to [openapi.json](./openapi.json).

---

## 2. Spec Validation (`python validate_openapi.py deliverables/openapi.json`)
```text
VALID OpenAPI 3.0.1 spec: 8 paths, 18 operations, 14 schemas, 14 resolved $refs (0 broken).
```

---

## 3. Swagger UI & Endpoints Covered (18 Operations across 8 Paths)
- **Local Swagger UI URL (when running `mvn spring-boot:run`)**: `http://localhost:8080/swagger-ui.html`
- **Local OpenAPI JSON URL**: `http://localhost:8080/v3/api-docs`

| Tag | Paths Documented | Operations | Documented Responses & Examples |
| :--- | :--- | :---: | :--- |
| **Books** | `/api/v1/books`, `/api/v1/books/{id}`, `/api/v1/books/groups` | 8 | `200`, `201` (+ `Location`), `204`, `400`, `404`, `409` (`ProblemDetail`) |
| **Smart Banking - Accounts** | `/api/v1/accounts`, `/api/v1/accounts/{accountNumber}`, `/api/v1/accounts/{accountNumber}/transactions` | 8 | `200`, `201` (+ `Location`), `204`, `400`, `404`, `422` (`ProblemDetail`) |
| **Smart Banking - Customers** | `/api/v1/customers/{customerId}/accounts` | 1 | `200`, `400`, `404` (`ProblemDetail`) |
| **Smart Banking - Transfers** | `/api/v1/transfers` | 1 | `201`, `400`, `404`, `422` (`ProblemDetail`) |
