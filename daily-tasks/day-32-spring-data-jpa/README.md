# 📅 Day 32: Spring Data JPA — Part 1

## 📋 Task Overview
- **Topic:** `Spring Data JPA — Part 1` (`Repositories; query methods; schema generation`)
- **Module / Sprint:** Week 6, Sprint 3 · Module 6
- **Daily Hands-on Task:** Connect the Books API to relational storage (MySQL profile + persistent file-backed H2 MySQL-mode): `@Entity`, `@Id`/`@GeneratedValue`, `JpaRepository`, derived query (`findByAuthorContainingIgnoreCase`), JPQL & native `@Query`, and Flyway schema migrations (`ddl-auto: validate`).
- **Project Task:** Replace in-memory storage in the Smart Banking Accounts module with JPA entities (`BranchEntity`, `CustomerEntity`, `AccountEntity`, `TransactionEntity`), Spring Data JPA repositories, `@Transactional` service boundaries, and Flyway migrations matching the 3NF SQL schema.
- **Deliverables:** Migration scripts ([V1__init_schema.sql](./src/main/resources/db/migration/V1__init_schema.sql), [V2__seed_data.sql](./src/main/resources/db/migration/V2__seed_data.sql)) + repository code + [jpa-persistence-report.md](./deliverables/jpa-persistence-report.md)
- **Git Commit:** `day-32: spring-data-jpa`
- **Done When Criteria:** `Data persists across restarts`

---

## 🏗️ Architecture & Project Structure
```text
day-32-spring-data-jpa/
├── deliverables/
│   └── jpa-persistence-report.md                    # Flyway + Hibernate validate + restart durability report
├── notes/
│   ├── flyway-migrations-vs-ddl-auto.md
│   └── jpa-entities-and-repositories.md
├── src/
│   ├── main/
│   │   ├── java/com/hcl/jpa/
│   │   │   ├── banking/                             # JPA Entities, Repositories, @Transactional Service, Controllers
│   │   │   ├── books/                               # BookEntity, BookRepository (derived + @Query), Service, Controller
│   │   │   ├── common/                              # GlobalExceptionHandler (RFC 7807 ProblemDetail)
│   │   │   └── JpaPersistenceApplication.java
│   │   └── resources/
│   │       ├── db/migration/
│   │       │   ├── V1__init_schema.sql              # Books + 3NF Smart Banking schema
│   │       │   └── V2__seed_data.sql                # Deterministic seed dataset
│   │       ├── application.yml                      # Persistent file-backed H2 (MODE=MySQL) + ddl-auto: validate
│   │       └── application-mysql.yml                # MySQL 8 profile (jdbc:mysql://localhost:3306/hcl_day32)
│   └── test/java/com/hcl/jpa/
│       ├── BankingJpaWebTest.java
│       ├── BookJpaAndFlywayTest.java
│       └── PersistenceAcrossRestartsTest.java         # Verifies durability across full Spring Boot restarts
├── pom.xml
└── README.md
```

---

## ⚙️ Build, Run & Verification
```bash
# Run JPA, Flyway, and restart-persistence integration tests
mvn test

# Run locally with persistent file-backed DB (data/hcl-day32-db)
mvn spring-boot:run

# Run against MySQL 8
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```
