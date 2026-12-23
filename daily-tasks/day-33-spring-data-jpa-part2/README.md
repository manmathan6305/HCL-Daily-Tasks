# 📅 Day 33: Spring Data JPA — Part 2

## 📋 Task Overview
- **Topic:** `Spring Data JPA — Part 2` (`Entity relationships; pagination & sorting; @Transactional`)
- **Module / Sprint:** Week 6, Sprint 3 · Module 6
- **Daily Hands-on Task:** Add `Author ↔ Book` (`@OneToMany`/`@ManyToOne`) and `Book ↔ Category` (`@ManyToMany`) relationships, paginated & sorted listing (`Pageable`/`Page`/`Sort`), `JOIN FETCH` fix for N+1 (verified with Hibernate `Statistics`), transactional `borrow` operation with rollback + `REQUIRES_NEW` audit log, and `@Version` optimistic locking conflict demo.
- **Project Task:** Add JPA relationships (`Customer ↔ Account`, `Branch ↔ Account`, `Account ↔ Transaction`), paginated/sorted listings with `JOIN FETCH`, and `@Transactional` atomic fund transfers protected by `@Version` optimistic locking and SQL `CHECK` constraints.
- **Deliverables:** Service & repository code + [jpa-part2-verification-report.md](./deliverables/jpa-part2-verification-report.md)
- **Git Commit:** `day-33: spring-data-jpa`
- **Done When Criteria:** `No N+1 in main list; rollback proven`

---

## 🏗️ Architecture & Project Structure
```text
day-33-spring-data-jpa-part2/
├── deliverables/
│   └── jpa-part2-verification-report.md             # Hibernate Statistics N+1 proof, rollback & @Version logs
├── notes/
│   ├── relationships-n-plus-one-and-pagination.md
│   └── transactional-rollback-and-optimistic-locking.md
├── src/
│   ├── main/
│   │   ├── java/com/hcl/jpapart2/
│   │   │   ├── banking/                             # Relationships, Page<AccountResponse>, @Transactional + @Version
│   │   │   ├── books/                               # Author/Book/Category/Borrow, JOIN FETCH, REQUIRES_NEW, @Version
│   │   │   ├── common/                              # GlobalExceptionHandler (409 on OptimisticLock)
│   │   │   └── JpaPart2Application.java
│   │   └── resources/
│   │       ├── db/migration/ (V1__init_schema.sql, V2__seed_data.sql)
│   │       ├── application.yml                      # Persistent H2 (MODE=MySQL) + hibernate.generate_statistics=true
│   │       └── application-mysql.yml
│   └── test/java/com/hcl/jpapart2/
│       ├── BankingRelationshipsAndConcurrencyTest.java
│       └── BookRelationshipsAndTransactionsTest.java
├── pom.xml
└── README.md
```

---

## ⚙️ Build, Run & Verification
```bash
# Run N+1 Statistics, @Transactional rollback, Pageable/Sort, and @Version tests
mvn test

# Run locally or against MySQL 8
mvn spring-boot:run
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```
