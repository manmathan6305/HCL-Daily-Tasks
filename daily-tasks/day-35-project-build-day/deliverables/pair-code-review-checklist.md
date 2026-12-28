# Pair Code Review Checklist — Concept Mandate Rows 5–6

**Service Under Review:** Smart Banking Service 1 (`com.hcl.banking`)  
**Mandate Scope:** Module 5 (Modern Java + 3NF SQL & ACID) & Module 6 (Spring Boot, REST, Validation, OpenAPI 3.0, Spring Data JPA Part 1 & 2)

| Row / Topic | Mandate Requirement | Service 1 Implementation | Status |
| :--- | :--- | :--- | :---: |
| **Row 5 (SQL & ACID)** | 3NF schema, FK/CHECK constraints, ACID rollback | `V1__init_schema.sql` (`branches`, `bank_customers`, `bank_accounts`, `account_transactions`), `CHECK (balance >= 0.00)` | Verified |
| **Row 6.1–6.2 (Spring Core/Boot)** | Constructor DI, profiles, Actuator, externalized YAML | `AccountService` constructor DI, `application.yml` + `application-mysql.yml`, `/actuator/health` | Verified |
| **Row 6.3–6.4 (REST & Content Neg.)** | Plural nouns, 201+Location, 204, JSON/XML, partial PATCH, nested URIs | `AccountController`, `CustomerAccountsController`, `TransferController` | Verified |
| **Row 6.5 (Validation & Errors)** | Bean Validation, custom validators, RFC 7807 `ProblemDetail` | `@ValidAccountOpening`, `@DistinctTransferAccounts`, `@Order(HIGHEST_PRECEDENCE)` `GlobalExceptionHandler` | Verified |
| **Row 6.6 (API Docs)** | Swagger UI + OpenAPI 3.0 spec with examples & error codes | `springdoc-openapi-starter-webmvc-ui`, `OpenApiConfig`, `@Operation`/`@ApiResponse`/`@Schema`, `openapi.json` | Verified |
| **Row 6.7–6.8 (JPA & Transactions)** | Flyway + `ddl-auto: validate`, `JOIN FETCH` (no N+1), `Pageable`/`Sort`, `@Transactional`, `@Version` | `AccountRepository.searchAccountsPaged`, `AccountEntity.version`, `VIA_DTO` pagination | Verified |
