# Day 33: Spring Data JPA Part 2 Verification Report

## 1. Automated Integration Tests (`mvn -B -o test`)
- **`BankingRelationshipsAndConcurrencyTest`**: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
  - **No N+1 in paginated accounts list**: `GET /api/v1/accounts?page=0&size=2&sort=balance,desc` verified via Hibernate `Statistics` (`prepareStatementCount <= 2` for data + count query) while resolving `customerName` and `branchName` via `JOIN FETCH`. Also verifies paginated `/api/v1/accounts/ACC10001/transactions`.
  - **Transactional transfer rollback**: `POST /api/v1/transfers` with `simulateCreditFailure=true` after flushing source debit and `DEBIT` transaction throws `BusinessRuleViolationException` (`422`), rolling back `ACC10001` (`125000.00`), `ACC10003` (`82000.50`), and `account_transactions` row count.
  - **Optimistic locking (`@Version`)**: Concurrent detached updates on `ACC10001` bump `@Version` (`0 -> 1`) for the first transaction and throw `ObjectOptimisticLockingFailureException` for the stale second transaction.
- **`BookRelationshipsAndTransactionsTest`**: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
  - **No N+1 in main list**: `GET /api/v1/books/with-details` executes **1 prepared SQL statement** (`JOIN FETCH b.author LEFT JOIN FETCH b.categories`); `GET /api/v1/books?page=0&size=2&sort=title,asc` executes **<= 2 prepared SQL statements** (`JOIN FETCH b.author` + count); `GET /api/v1/authors/1/books` returns Joshua Bloch's 2 books in **1 SQL statement**.
  - **Transactional borrow & rollback + `REQUIRES_NEW` audit**: Valid borrow decrements `availableCopies` (`4 -> 3`) and inserts `BorrowRecordEntity`; simulated failure rolls back both `availableCopies` (remains `3`) and `borrow_records` while `BorrowAuditService` (`Propagation.REQUIRES_NEW`) independently commits `ROLLED_BACK` in `borrow_audit_log`.
  - **Optimistic locking (`@Version`) HTTP conflict**: Stale `expectedVersion` on `PUT /api/v1/books/1` returns `409 Conflict` RFC 7807 `ProblemDetail` (`Concurrent Modification Conflict`).
- **Total**: `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
