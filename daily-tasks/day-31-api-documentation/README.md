# 📅 Day 31: API Documentation (OpenAPI 3.0 / Swagger)

## 📋 Task Overview
- **Topic:** `API Documentation` (`OpenAPI 3.0 / Swagger — generating, reading, validating API specs`)
- **Module / Sprint:** Week 6, Sprint 3 · Module 6
- **Daily Hands-on Task:** Add Swagger UI (`springdoc-openapi-starter-webmvc-ui`) to the Books API with descriptions, `@Operation`, `@ApiResponse`, `@Schema`, and `@ExampleObject` payloads; export `openapi.json` and validate it.
- **Project Task:** Document all Smart Banking endpoints (Accounts, Customer Accounts, Transactions, Transfers) in Swagger with request/response examples and RFC 7807 `ProblemDetail` error codes (`400`, `404`, `422`).
- **Deliverables:** Swagger UI (`http://localhost:8080/swagger-ui.html`) + [openapi.json](./deliverables/openapi.json) + [api-documentation-report.md](./deliverables/api-documentation-report.md)
- **Git Commit:** `day-31: api-documentation`
- **Done When Criteria:** `Every endpoint documented with examples`

---

## 🏗️ Architecture & Project Structure
```text
day-31-api-documentation/
├── deliverables/
│   ├── api-documentation-report.md                  # Spec validation, Swagger UI & endpoint coverage report
│   └── openapi.json                                 # Exported OpenAPI 3.0 specification (/v3/api-docs)
├── notes/
│   ├── contract-first-vs-code-first-and-spec-validation.md
│   └── openapi-and-springdoc-guide.md
├── src/
│   ├── main/
│   │   ├── java/com/hcl/apidoc/
│   │   │   ├── banking/                             # Documented Smart Banking Accounts, Customers, Transfers
│   │   │   ├── books/                               # Documented Books API + validation groups
│   │   │   ├── common/                              # GlobalExceptionHandler + OpenApiExamples
│   │   │   ├── config/OpenApiConfig.java            # Global OpenAPI Info, Servers, Tags
│   │   │   └── ApiDocumentationApplication.java
│   │   └── resources/application.yml
│   └── test/java/com/hcl/apidoc/
│       └── OpenApiDocumentationTest.java            # Verifies Swagger UI, /v3/api-docs & exports openapi.json
├── pom.xml
├── README.md
└── validate_openapi.py                              # Local OpenAPI 3.0 structural & $ref validator
```

---

## ⚙️ Build, Run & Verification
```bash
# Run integration tests and export deliverables/openapi.json
mvn test

# Validate exported OpenAPI 3.0 spec locally
python validate_openapi.py deliverables/openapi.json

# Start the server and open Swagger UI
mvn spring-boot:run
# Swagger UI: http://localhost:8080/swagger-ui.html
# OpenAPI JSON: http://localhost:8080/v3/api-docs
```
