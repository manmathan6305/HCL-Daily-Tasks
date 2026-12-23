# `@Transactional` Propagation, Rollback Rules & Optimistic Locking (`@Version`)

## 1. `@Transactional` Rollback & Propagation
- **Default Rollback Rule**: Spring rolls back automatically on **unchecked (`RuntimeException` / `Error`)** exceptions, and commits on checked exceptions unless `rollbackFor = ...` is configured.
- **Atomic Borrow (`BookService.borrowBook`)**:
  1. Decrements `book.availableCopies` and flushes.
  2. Inserts a `BorrowRecordEntity` and flushes.
  3. If a downstream check fails (`BusinessRuleViolationException`), Spring rolls back **both** the copy decrement and the borrow record.
- **`Propagation.REQUIRED` vs `Propagation.REQUIRES_NEW`**:
  - `BorrowAuditService.recordAudit(...)` uses `@Transactional(propagation = Propagation.REQUIRES_NEW)` so the `ROLLED_BACK` audit entry commits in its own independent transaction even when the outer `borrowBook` transaction rolls back.
- **Atomic Fund Transfer (`AccountService.transfer`)**:
  - Debits `source`, inserts `DEBIT` ledger row, credits `destination`, inserts `CREDIT` ledger row inside one `@Transactional` boundary. A mid-transfer failure rolls back the already-flushed debit and `DEBIT` transaction row.

---

## 2. Optimistic Locking with `@Version`
Both `BookEntity` and `AccountEntity` include:
```java
@Version
@Column(name = "version", nullable = false)
private Long version;
```
Hibernate appends `WHERE id = ? AND version = ?` to `UPDATE` statements and increments `version` on commit. If a concurrent transaction modified the row first (`affectedRows == 0`), Hibernate throws `ObjectOptimisticLockingFailureException`, which `GlobalExceptionHandler` maps to **`409 Conflict` RFC 7807 `ProblemDetail`**.
