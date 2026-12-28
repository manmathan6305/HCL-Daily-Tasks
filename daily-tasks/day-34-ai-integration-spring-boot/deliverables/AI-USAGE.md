# AI-USAGE.md — Smart Banking Module 2: Loans (`day-34: ai-integration-spring-boot`)

**Project:** Smart Banking & Financial Ledger — Module 2 (`loan_applications`)  
**Module / Sprint:** Week 6 · Sprint 3 · Module 6  
**Topic:** AI Integration (Spring Boot)  
**Verification Suite:** `MemberAndLoanAiReviewTest` (`mvn -B -o test`)

---

## 1. Copilot Prompt Used for Module 2 Boilerplate
> *"Generate a Spring Boot 3 CRUD module for Smart Banking Loan Applications (`loan_applications` linked to `bank_customers` and `bank_accounts`) with entity, repository, service, and REST controller supporting applying for a loan, viewing customer loans, and approving/disbursing a loan."*

---

## 2. Violations Found in Copilot Output & Fixed (`7` Violations Logged)

### Issue 1 — Verbs in URLs (`@PostMapping("/applyLoan")`, `@PutMapping("/disburseLoan/{id}")`)
- **AI Output (Before):** `@RequestMapping("/api/loans")` with `/applyLoan`, `/getLoansByCustomer/{custId}`, `/disburseLoan/{id}`.
- **Fix Applied:** Replaced with RESTful plural noun URIs in `LoanController`:
  - `GET /api/v1/loans`
  - `GET /api/v1/loans/{loanId}`
  - `GET /api/v1/customers/{customerId}/loans`
  - `POST /api/v1/loans`
  - `PATCH /api/v1/loans/{loanId}`

### Issue 2 — JPA Entities Exposed Directly in Controller Responses
- **AI Output (Before):** `public List<LoanEntity> getLoans()` returned `LoanEntity` directly, triggering `LazyInitializationException` (`open-in-view=false`) and leaking internal `@Version` and DB columns.
- **Fix Applied:** Introduced Java 21 DTO records (`CreateLoanRequest`, `UpdateLoanStatusRequest`, `LoanResponse`) with explicit mapper conversion inside `@Transactional` service boundaries.

### Issue 3 — Missing `@Valid` / `@Validated` & Bean Validation Annotations
- **AI Output (Before):** No `@Valid` on `@RequestBody`, no `@DecimalMin` on `principalAmount`, no `@Min`/`@Max` on `tenureMonths`, and no `@Pattern` on `customerId` / `loanId`.
- **Fix Applied:** Annotated controller class with `@Validated`, request bodies with `@Valid`, path/query parameters with `@Pattern`, and DTOs with `@NotBlank`, `@Pattern`, `@DecimalMin("1000.00")`, `@DecimalMax("36.00")`, `@Min(6)`, `@Max(360)`.

### Issue 4 — Wrong HTTP Status Codes (`200 OK` on Create, `500` on Bad Input/Not Found)
- **AI Output (Before):** `POST` returned `ResponseEntity.ok(saved)` (`200 OK`) and missing records threw raw `RuntimeException` (`500`).
- **Fix Applied:** `POST /api/v1/loans` returns `201 Created` with `Location` header; `GlobalExceptionHandler` maps validation failures to `400 ProblemDetail`, missing IDs to `404`, and invalid state transitions (`PENDING -> DISBURSED` without `APPROVED`) to `422`.

### Issue 5 — Field Injection (`@Autowired private LoanRepository repo;`)
- **AI Output (Before):** Used field injection in `LoanService` and `LoanController`.
- **Fix Applied:** Switched to strict constructor injection with `private final` fields.

### Issue 6 — No Pagination on `GET /api/v1/loans` & N+1 Lazy Fetch
- **AI Output (Before):** `loanRepository.findAll()` returned unbounded `List<LoanEntity>` and loaded `customer` / `disbursementAccount` lazily per row.
- **Fix Applied:** Added `Pageable` (`@PageableDefault`) + `@Query` with `JOIN FETCH l.customer JOIN FETCH l.disbursementAccount` + explicit `countQuery` returning `Page<LoanResponse>` (serialized cleanly via `PageSerializationMode.VIA_DTO`).

### Issue 7 — Missing `@Transactional` & Optimistic Locking on Loan Disbursement
- **AI Output (Before):** `disburseLoan` updated `loan.status` and `account.balance` without `@Transactional` or `@Version`, risking partial writes and lost updates.
- **Fix Applied:** Added `@Transactional` on `LoanService.updateStatus(...)` and `@Version` on both `LoanEntity` and `LoanDisbursementAccount`, ensuring loan status transition + account credit commit atomically or roll back together.
