# Sprint 3 Review — 5-Minute Swagger Demo Script (`Service 1`)

**Service Demoed:** Smart Banking Accounts Service (`day-35-project-build-day`)  
**Swagger UI:** `http://localhost:8080/swagger-ui.html`  
**OpenAPI Spec:** `../day-35-project-build-day/deliverables/openapi.json` (`6 paths, 11 operations, 12 schemas, 0 broken $refs`)

---

## 1. 5-Minute Live Demo Flow
1. **Minute 0:00–1:00 — Swagger UI & Spec Health**:
   - Open `/swagger-ui.html` and `/actuator/health` (`{"status":"UP"}`).
   - Show grouped tags (`Accounts`, `Customers`, `Transfers`) and RFC 7807 `ProblemDetail` schema.
2. **Minute 1:00–2:30 — REST CRUD, Content Negotiation & Pagination**:
   - `GET /api/v1/accounts?page=0&size=2&sort=balance,desc` -> `200 OK` (`VIA_DTO` page with `customerName` & `branchName` loaded via `JOIN FETCH`, zero N+1).
   - `GET /api/v1/accounts/ACC10001` with `Accept: application/xml` -> `200 OK` XML payload.
   - `POST /api/v1/accounts` (FD with `25000.00`) -> `201 Created` + `Location` header.
   - `PATCH /api/v1/accounts/ACC10001` (`{"branchCode":"BR002"}`) -> `200 OK` partial update preserving balance/status.
   - `DELETE /api/v1/accounts/ACC10004` (zero-balance dormant account) -> `204 No Content`.
3. **Minute 2:30–3:45 — Validation & RFC 7807 `ProblemDetail`**:
   - `POST /api/v1/accounts` with FD `initialDeposit: 5000.00` & invalid email -> `400 Bad Request` `ProblemDetail` with `fieldErrors` on `initialDeposit` and `ownerEmail`.
   - `POST /api/v1/transfers` with identical source & destination (`ACC10001`) -> `400 Bad Request` via `@DistinctTransferAccounts`.
4. **Minute 3:45–5:00 — `@Transactional` Rollback & `@Version` Concurrency**:
   - `POST /api/v1/transfers` with `simulateCreditFailure=true` -> `422 Unprocessable Entity`, proving `ACC10001` balance (`125000.00`) and ledger row count roll back cleanly.

---

## 2. Q&A Defense Summary
1. **Q1: Why use `JOIN FETCH` with an explicit `countQuery` instead of `FetchType.EAGER` or plain `findAll()`?**  
   `FetchType.EAGER` loads parent/child graphs on every query regardless of use case, while `LAZY` without `JOIN FETCH` triggers `1 + N` SQL queries when mapping `customer.fullName` and `branch.branchName`. Combining `JOIN FETCH` on `@ManyToOne` associations with a separate `countQuery` keeps SQL to at most 2 statements while preserving DB-level `LIMIT`/`OFFSET` pagination.
2. **Q2: How do you prevent lost updates during concurrent account transfers?**  
   `AccountEntity` uses `@Version` optimistic locking (`WHERE account_number = ? AND version = ?`) inside a `@Transactional` boundary, plus a DB `CHECK (balance >= 0.00)` constraint. Any stale concurrent write raises `ObjectOptimisticLockingFailureException`, mapped by `GlobalExceptionHandler` to `409 Conflict` `ProblemDetail`, and rolls back the transaction.
