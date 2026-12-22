# Day 32: Spring Data JPA & Flyway Persistence Report

## 1. Automated Integration Tests (`mvn -B -o test`)
- **`BankingJpaWebTest`**: `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`
  - Verifies Flyway-seeded customer accounts (`CUST001`), JPQL `sumActiveBalanceByCustomerId` (`207000.50`), `@Transactional` debit posting (`120000.00`), ledger history query (`searchTransactions`), and atomic inter-account transfer (`ACC10001 -> ACC10003`).
- **`BookJpaAndFlywayTest`**: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`
  - Verifies Flyway `V1__init_schema.sql` & `V2__seed_data.sql` with `spring.jpa.hibernate.ddl-auto=validate`.
  - Verifies derived query `findByAuthorContainingIgnoreCase` (`/api/v1/books/by-author?author=bloch`), JPQL `@Query` `searchBooks`, native `@Query` `findAvailableBooksNative` (`/api/v1/books/available`), JPA save persistence, and `409 Conflict` on duplicate ISBN.
- **`PersistenceAcrossRestartsTest`**: `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`
  - Boots `JpaPersistenceApplication` (#1) against a file-backed database (`MODE=MySQL`, `ddl-auto=validate`), inserts a new book, opens a new FD account, executes a transfer, and shuts down cleanly.
  - Boots a fresh `JpaPersistenceApplication` (#2) against the same database file (`Current version of schema "public": 2 — Schema "public" is up to date`) and verifies the inserted book, opened account balance (`30000.00`), debited source balance (`120000.00`), and ledger transaction persisted across the restart.
- **Total**: `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).

---

## 2. Flyway Migration & Repository Inventory
| Layer | Artifact | Key Features |
| :--- | :--- | :--- |
| **Schema DDL** | [V1__init_schema.sql](../src/main/resources/db/migration/V1__init_schema.sql) | `books`, `branches`, `bank_customers`, `bank_accounts`, `account_transactions`, FKs, CHECKs, indexes |
| **Seed DML** | [V2__seed_data.sql](../src/main/resources/db/migration/V2__seed_data.sql) | 4 books, 3 branches, 4 customers, 4 accounts, 2 transactions |
| **Books Repo** | [BookRepository.java](../src/main/java/com/hcl/jpa/books/repository/BookRepository.java) | `findByAuthorContainingIgnoreCase`, `existsByIsbn`, JPQL `searchBooks`, native `findAvailableBooksNative` |
| **Banking Repos** | [AccountRepository.java](../src/main/java/com/hcl/jpa/banking/repository/AccountRepository.java), [TransactionRepository.java](../src/main/java/com/hcl/jpa/banking/repository/TransactionRepository.java) | Derived queries + JPQL `searchAccounts`, `sumActiveBalanceByCustomerId`, `searchTransactions` |
