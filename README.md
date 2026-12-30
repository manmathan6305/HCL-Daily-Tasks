# 🚀 HCL Java Full Stack & Engineering Track - Daily Hands-on Tasks

This repository tracks the sequential daily hands-on coding tasks and the **Smart Banking** domain project for the HCL Java Full Stack Training Program (Weeks 1–6 / Sprints 1–3).

## 🎯 Program Objective
The daily tasks build progressive competency across Core & Modern Java (Java 21 LTS), relational database design & SQL transactions, Spring Core & Spring Boot, RESTful API design & development, Bean Validation & RFC 7807 error handling, OpenAPI 3.0 / Swagger documentation, and Spring Data JPA persistence with Flyway migrations.

## 🛠️ Technologies & Tools Used
- **Language:** Java 21 (LTS)
- **Frameworks & Persistence:** Spring Boot 3.3.5 (Web MVC, Validation, Actuator, Spring Data JPA / Hibernate), Flyway Migrations, `springdoc-openapi` (Swagger UI)
- **Databases:** MySQL 8, SQLite (SQL checkpoints), H2 (`MODE=MySQL`)
- **Build & API Tools:** Apache Maven (multi-profile builds), Postman, Python validation scripts
- **Version Control:** Git & GitHub
- **IDE / Environment:** Antigravity / VS Code / IntelliJ / Terminal CLI
- **Key Concepts:** JVM Architecture, OOP & Design Patterns, Collections & Generics, Functional Programming & Streams, Concurrency (`CompletableFuture`), SQL Normalization (3NF) & ACID Transactions, IoC/DI, RESTful APIs & Content Negotiation, Bean Validation & RFC 7807 `ProblemDetail`, OpenAPI 3.0 Specs, JPA Entity Relationships, N+1 Prevention (`JOIN FETCH`), `Pageable`/`Sort`, `@Transactional` Rollback, and `@Version` Optimistic Locking

## 📅 Daily Progress Tracker

| Day | Task | Topic | Status | Short Description | Git Commit Message | Folder |
| --- | --- | --- | --- | --- | --- | --- |
| Day 1 | Daily Task 1 | Java Platform Basics + Agile/Scrum | Completed | JDK 21 installation, JVM PlatformInfo inspector, bytecode disassembly with `javap -c` | `day-1: java-platform-basics` | [Day 1](./daily-tasks/day-01-java-platform-agile) |
| Day 2 | Daily Task 2 | Language Fundamentals + Git Fundamentals | Completed | Monthly Usage Analyser with 1D/2D arrays, slab billing constants, overflow prevention, ternary grades | `day-2: language-fundamentals` | [Day 2](./daily-tasks/day-02-language-fundamentals-git) |
| Day 3 | Daily Task 3 | Control Flow + Maven | Completed | ATM Simulator console application with PIN verification, switch-menu, transaction statement, Maven packaging & dev/prod profiles | `day-3: control-flow` | [Day 3](./daily-tasks/day-03-control-flow-maven) |
| Day 4 | Daily Task 4 | OOP Concepts + IDE & Debugging | Completed | BankAccount domain model with constructor chaining, encapsulation, debugger watchpoints & hot code replace | `day-4: oop-concepts` | [Day 4](./daily-tasks/day-04-oop-debugging) |
| Day 5 | Daily Task 5 | Inheritance & Polymorphism + Branching | Completed | Payment hierarchy (Card/UPI/Cash), Refundable interface, Git conflict resolution simulation & rebase workflow | `day-5: inheritance-polymorphism` | [Day 5](./daily-tasks/day-05-inheritance-polymorphism) |
| Day 6 | Daily Task 6 | Exception Handling + AI Debugging | Completed | Custom checked/unchecked exceptions, chained causes, multi-catch, guaranteed finally audit, and AI error analysis | `day-6: exception-handling` | [Day 6](./daily-tasks/day-06-exception-handling) |
| Day 7 | Daily Task 7 | Collections Framework — Part 1 | Completed | Library Waitlist: ArrayList catalogue, LinkedHashSet de-dup, ArrayDeque waitlist, PriorityQueue faculty-first, Iterator remove for overdue items, ArrayList vs LinkedList benchmark | `day-7: collections-framework` | [Day 7](./daily-tasks/day-07-collections-framework-part1) |
| Day 8 | Daily Task 8 | Collections Framework — Part 2 | Completed | Employee Directory: HashMap lookup, frequency count with merge, TreeMap department report, Comparable by id, top 5 salary Comparator chain, missing-hashCode bug demo and fix | `day-8: collections framework` | [Day 8](./daily-tasks/day-08-collections-framework-part2) |
| Day 9 | Daily Task 9 | Generics & Try-With-Resources | Completed | Generic Toolkit: Pair<K,V>, Box<T extends Number>, <T extends Comparable<T>> max(), PECS wildcards, CSV ingestion with try-with-resources, AutoCloseable LIFO close order, generic CrudRepository<T,ID> | `day-9: generics` | [Day 9](./daily-tasks/day-09-generics) |
| Day 10 | Daily Task 10 | Memory Management & Garbage Collection | Completed | Memory Lab: StackOverflowError depth (-Xss), OutOfMemoryError (-Xmx), String += vs StringBuilder benchmark, -Xlog:gc analysis, Integer cache pitfall, Stack/Heap architecture diagram | `day-10: memory-management` | [Day 10](./daily-tasks/day-10-memory-management) |
| Day 11 | Daily Task 11 | AI Integration (Core Java) | Completed | Prompt & Review Drill: Vague vs Specific prompt comparison, review checklist for AI code, 5 critical issues found & fixed, StudentService, Course Enrollment (FR7), Academic Transcript (FR8) | `day-11: ai-integration-core-java` | [Day 11](./daily-tasks/day-11-ai-integration-core-java) |
| Day 12 | Daily Task 12 | ASSESSMENT 1 — Core Java Checkpoint | Completed | 3-hr practical: Consolidated application implementing 2 core business flows (Library waitlist dispatch & Enterprise workforce intelligence), warm-up quiz, rubric evaluation (100/100), release tag v1.0-core-java | `day-12: assessment-1` | [Day 12](./daily-tasks/day-12-assessment-1) |
| Day 13 | Daily Task 13 | Functional Programming | Completed | Product Filter Engine: Composed Predicates (and, or, negate), Function chains (andThen, compose), Consumer reporting, Supplier fallback defaults, 4 kinds of method references, lambda strategy patterns | `day-13: functional-programming` | [Day 13](./daily-tasks/day-13-functional-programming) |
| Day 14 | Daily Task 14 | Streams API | Completed | Sales Analytics: Revenue by category (groupingBy + summingDouble), top 3 customers, orders partitioned by status, summary statistics, comma-joined product catalog, sequential vs parallel stream benchmark (4.6x speedup) | `day-14: streams-api` | [Day 14](./daily-tasks/day-14-streams-api) |
| Day 15 | Daily Task 15 | Optional & DateTime | Completed | Subscription Calculator: compute expiry dates, days remaining, grace periods and IST/UTC conversions with java.time; refactor a null-heavy lookup service to return Optional and use orElseThrow with a custom exception | `day-15: optional-date-time` | [Day 15](./daily-tasks/day-15-optional-date-time) |
| Day 16 | Daily Task 16 | Concurrency Essentials | Completed | Price Aggregator: fetch prices from 3 simulated slow suppliers (sleep 1-2 s) sequentially, then with ExecutorService + Callable, then with CompletableFuture allOf; handle one supplier failing with exceptionally; compare timings (2.5x speedup) | `day-16: concurrency-essentials` | [Day 16](./daily-tasks/day-16-concurrency-essentials) |
| Day 17 | Daily Task 17 | Java 9-21 Features + Immutable Collections & Modern APIs | Completed | Shape & Invoice Lab: sealed interface Shape permits Circle, Rectangle, Triangle (records) with exhaustive pattern-matching switch for area; text block invoice email; UnsupportedOperationException on List.of; strip/isBlank sanitization | `day-17: java-9-21-features` | [Day 17](./daily-tasks/day-17-java-9-21-features) |
| Day 18 | Daily Task 18 | Relational Database Concepts | Completed | Normalization Workshop: flat "college_registrations" spreadsheet normalized step-by-step (0NF -> 1NF -> 2NF -> 3NF) with anomaly proofs; project ER diagram with full cardinalities and keys; NormalizationSimulator | `day-18: relational-database-concepts` | [Day 18](./daily-tasks/day-18-relational-database-concepts) |
| Day 19 | Daily Task 19 | CRUD Operations | Completed | Employees & departments database: DDL/DML schema, multi-row seed (30 employees, 6 depts), 12 filtering/sorting queries (BETWEEN, LIKE, IN, IS NULL, LIMIT), safe transaction updates, project schema & seed (>= 20 rows per table) | `day-19: crud-operations` | [Day 19](./daily-tasks/day-19-crud-operations) |
| Day 20 | Daily Task 20 | Joins & Aggregations | Completed | E-commerce reporting: 10 queries (LEFT JOIN + IS NULL for zero-order customers, revenue per category, HAVING threshold filters, employee-manager self-join, UNION catalog, COUNT(*) vs COUNT(col)), 5 project reports with GROUP BY/HAVING | `day-20: joins-aggregations` | [Day 20](./daily-tasks/day-20-joins-aggregations) |
| Day 21 | Daily Task 21 | Views, Indexing & Constraints | Completed | Constraints test suite (CHECK, UNIQUE, NOT NULL, DEFAULT, ON DELETE CASCADE/RESTRICT proven with failing inserts), composite index with before/after EXPLAIN query plan analysis (Table Scan vs Index Search), 2 reporting/security views | `day-21: views-indexing-constraints` | [Day 21](./daily-tasks/day-21-views-indexing-constraints) |
| Day 22 | Daily Task 22 | Transactions | Completed | Bank Transfer Lab: money transfer with COMMIT, forced failure with ROLLBACK proving consistency, nested savepoints, two-session lost update reproduction and resolution using pessimistic row locking (SELECT ... FOR UPDATE) | `day-22: transactions` | [Day 22](./daily-tasks/day-22-transactions) |
| Day 23 | Daily Task 23 | AI Integration (Modern Java + SQL) | Completed | AI Validation Lab: 3 stream pipelines & 3 SQL reports verified against deterministic datasets; Smart Banking AI-USAGE.md logging 3 stream fixes (side effects, toMap crashes, readability) & 3 SQL fixes (join type, fan-out/GROUP BY, HAVING vs WHERE) | `day-23: ai-integration-modern-java` | [Day 23](./daily-tasks/day-23-ai-integration-modern-java) |
| Day 24 | Daily Task 24 | ASSESSMENT 2 — SQL Checkpoint | Completed | 2.5-hr practical on A2 SQL rubric (100/100): Final 3NF Smart Banking schema (branches, customers, accounts, transactions), seed dataset, 10 trainer business queries, constraint/EXPLAIN/ACID rollback verification | `day-24: assessment-2` | [Day 24](./daily-tasks/day-24-assessment-2) |
| Day 25 | Daily Task 25 | Spring Core Concepts | Completed | NotificationLab: NotificationSender with Email (@Primary) and SMS (@Qualifier) via strict constructor DI, @Configuration @Bean formatter, @PostConstruct/@PreDestroy lifecycle logs, singleton vs prototype identityHashCode comparison, Smart Banking project beans plan | `day-25: spring-core-concepts` | [Day 25](./daily-tasks/day-25-spring-core-concepts) |
| Day 26 | Daily Task 26 | Spring Boot Fundamentals | Completed | Smart Banking service skeleton (banking-service) with web + actuator starters, 5 externalized @ConfigurationProperties settings, dev/test/prod YAML profiles, @ConditionalOnProperty logger, and captured --debug auto-configuration report | `day-26: spring-boot-fundamentals` | [Day 26](./daily-tasks/day-26-spring-boot-fundamentals) |
| Day 27 | Daily Task 27 | REST Design Principles | Completed | School Library REST API design (14 endpoints + HATEOAS), critique & fix of 10 bad endpoint anti-patterns, full Smart Banking REST API design table (18 endpoints), and automated naming/status-code linter | `day-27: rest-design-principles` | [Day 27](./daily-tasks/day-27-rest-design-principles) |
| Day 28 | Daily Task 28 | RESTful API Development — Part 1 | Completed | Books CRUD & query-param search API (201 + Location on create, 204 on delete) + Smart Banking Accounts Module 1 controllers, Java 21 DTO records, mapper layer, MockMvc tests, and Postman collection | `day-28: restful-api-development` | [Day 28](./daily-tasks/day-28-restful-api-development) |
| Day 29 | Daily Task 29 | RESTful API Development — Part 2 | Completed | JSON & XML content negotiation (Accept/produces/consumes), true partial PATCH, nested /authors/{id}/books, X-API-Version=2 header versioning, complete Smart Banking Accounts + nested /accounts/{accountNumber}/transactions & /customers/{customerId}/accounts, and updated Postman collection | `day-29: restful-api-development` | [Day 29](./daily-tasks/day-29-restful-api-development) |
| Day 30 | Daily Task 30 | Validation & Error Handling | Completed | Jakarta Bean Validation, custom validators (@ValidIsbn, @ValidCopyCounts, @ValidAccountOpening, @DistinctTransferAccounts), ValidationGroups (OnCreate/OnUpdate), global @RestControllerAdvice returning RFC 7807 ProblemDetail with fieldErrors (400/404/409/422, never 500), 13 MockMvc tests, and Postman collection | `day-30: validation-error-handling` | [Day 30](./daily-tasks/day-30-validation-error-handling) |
| Day 31 | Daily Task 31 | API Documentation | Completed | OpenAPI 3.0 & Swagger UI via springdoc-openapi-starter-webmvc-ui across Books API and Smart Banking API (18 operations, 14 schemas) with @Tag, @Operation, @Parameter, @Schema, @ApiResponse, request/ProblemDetail examples, exported & validated openapi.json | `day-31: api-documentation` | [Day 31](./daily-tasks/day-31-api-documentation) |
| Day 32 | Daily Task 32 | Spring Data JPA — Part 1 | Completed | Books & 3NF Smart Banking JPA entities (@Id/@GeneratedValue/@Column), JpaRepository derived queries (findByAuthorContainingIgnoreCase), JPQL & native @Query, Flyway V1/V2 migrations (ddl-auto: validate), MySQL + persistent file-backed DB, and restart-durability test | `day-32: spring-data-jpa` | [Day 32](./daily-tasks/day-32-spring-data-jpa) |
| Day 33 | Daily Task 33 | Spring Data JPA — Part 2 | Completed | Author↔Book↔Category & Customer↔Branch↔Account↔Transaction JPA relationships, JOIN FETCH N+1 fix (verified via Hibernate Statistics), Pageable/Sort pagination, @Transactional borrow & transfer rollback + REQUIRES_NEW audit log, and @Version optimistic locking (409 Conflict) | `day-33: spring-data-jpa` | [Day 33](./daily-tasks/day-33-spring-data-jpa-part2) |
| Day 34 | Daily Task 34 | AI Integration (Spring Boot) | Completed | Audited Copilot-generated Library Members CRUD (7 fixes) & Smart Banking Loans Module 2 (7 fixes: DTOs, plural URIs, 201+Location/204, @Valid, constructor DI, Pageable+JOIN FETCH, @Transactional disbursement) logged in AI-USAGE.md | `day-34: ai-integration-spring-boot` | [Day 34](./daily-tasks/day-34-ai-integration-spring-boot) |
| Day 35 | Daily Task 35 | Project Build Day — Service 1 | Completed | Consolidated Smart Banking Accounts Service (REST, JSON/XML, partial PATCH, Bean Validation, RFC 7807 ProblemDetail, Swagger/OpenAPI, JPA + Flyway + JOIN FETCH + @Transactional + @Version, Actuator) with pair code review resolved | `day-35: project-build-day` | [Day 35](./daily-tasks/day-35-project-build-day) |
| Day 36 | Daily Task 36 | Sprint 3 Review — Swagger Demo | Completed | 5-minute Swagger demo walkthrough of Service 1 (11 operations), Q&A defense, Sprint 3 retrospective (what went well / to improve), and updated Sprint 4 Security backlog plan | `day-36: sprint-3-review` | [Day 36](./daily-tasks/day-36-sprint-3-review) |
| Day 37 | Daily Task 37 | Authentication & Authorization | Completed | Spring Security 6 SecurityFilterChain, in-DB BCrypt users (USER/ADMIN, CUSTOMER/TELLER/ADMIN), URL + @PreAuthorize RBAC, CORS/CSRF config, custom 401/403 RFC 7807 JSON handlers, and Postman collection | `day-37: authentication-authorization` | [Day 37](./daily-tasks/day-37-authentication-authorization) |
| Day 38 | Daily Task 38 | JWT Authentication | Completed | Stateless JWT login/refresh/logout (5-min access token, refresh rotation, DB jti revocation list), OncePerRequestFilter rejecting tampered/expired/revoked tokens, anti-IDOR @PreAuthorize ownership checks, sequence diagram, and Postman collection | `day-38: jwt-authentication` | [Day 38](./daily-tasks/day-38-jwt-authentication) |
| Day 39 | Daily Task 39 | AI Integration (Security) | Completed | Flaw Hunt auditing 3 AI-generated security configs (all 11 planted flaws detected & fixed: broad permitAll, CORS wildcard+credentials, stateful CSRF, weak secret, no expiry, token logging, missing type/method-sec, NoOpPasswordEncoder, IDOR) + AI-USAGE.md review | `day-39: ai-integration-security` | [Day 39](./daily-tasks/day-39-ai-integration-security) |

## 📁 Repository Directory Structure

```text
HCL-Daily-Tasks/
├── daily-tasks/day-01-java-platform-agile/
│   ├── notes/
│   │   ├── agile-scrum-basics.md
│   │   └── java-platform-basics.md
│   ├── src/
│   │   └── PlatformInfo.java
│   └── README.md
├── daily-tasks/day-02-language-fundamentals-git/
│   ├── notes/
│   │   ├── git-fundamentals.md
│   │   └── language-fundamentals.md
│   ├── src/
│   │   └── MonthlyUsageAnalyser.java
│   └── README.md
├── daily-tasks/day-03-control-flow-maven/
│   ├── notes/
│   │   ├── control-flow.md
│   │   └── maven-basics.md
│   ├── src/
│   │   └── main/java/ATMSimulator.java
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-04-oop-debugging/
│   ├── notes/
│   │   ├── debugging-guide.md
│   │   └── oop-concepts.md
│   ├── src/
│   │   └── com/hcl/bank/BankAccount.java
│   └── README.md
├── daily-tasks/day-05-inheritance-polymorphism/
│   ├── notes/
│   │   ├── git-branching-merging.md
│   │   ├── inheritance.md
│   │   └── polymorphism.md
│   ├── src/
│   │   └── com/hcl/payment/
│   │       ├── CardPayment.java
│   │       ├── CashPayment.java
│   │       ├── Payment.java
│   │       ├── PaymentDemo.java
│   │       ├── Refundable.java
│   │       └── UPIPayment.java
│   └── README.md
├── daily-tasks/day-06-exception-handling/
│   ├── deliverables/
│   │   └── .gitkeep
│   ├── notes/
│   │   ├── ai-stack-trace-debugging.md
│   │   ├── checked-vs-unchecked.md
│   │   └── exception-handling.md
│   ├── src/
│   │   ├── exceptions/
│   │   │   ├── InsufficientStockException.java
│   │   │   └── InvalidQuantityException.java
│   │   └── OrderProcessor.java
│   └── README.md
├── daily-tasks/day-07-collections-framework-part1/
│   ├── deliverables/
│   │   └── timing-table.md
│   ├── notes/
│   │   ├── collections-overview.md
│   │   ├── iterators-and-concurrency.md
│   │   ├── list-vs-set-internals.md
│   │   └── queues-and-deques.md
│   ├── src/
│   │   ├── benchmark/CollectionPerformanceBenchmark.java
│   │   ├── model/Book.java, PatronType.java, ReservationRequest.java
│   │   ├── service/LibraryWaitlistService.java
│   │   └── LibraryWaitlistApp.java
│   └── README.md
├── daily-tasks/day-08-collections-framework-part2/
│   ├── notes/
│   │   ├── comparable-vs-comparator.md
│   │   ├── hashcode-and-equals-contract.md
│   │   └── map-internals-and-implementations.md
│   ├── src/
│   │   ├── model/Department.java, Employee.java
│   │   ├── service/EmployeeDirectoryService.java, MissingHashCodeBugDemo.java
│   │   └── EmployeeDirectory.java
│   └── README.md
├── daily-tasks/day-09-generics/
│   ├── data/
│   │   └── products.csv
│   ├── notes/
│   │   ├── bounded-types-and-pecs.md
│   │   ├── generics-fundamentals-type-erasure.md
│   │   └── try-with-resources-and-autocloseable.md
│   ├── src/
│   │   ├── model/Product.java
│   │   ├── repository/CrudRepository.java, InMemoryRepository.java
│   │   ├── resource/AuditLoggerResource.java, DatabaseConnectionResource.java
│   │   ├── toolkit/Box.java, GenericToolkit.java, Pair.java
│   │   └── GenericApplication.java
│   └── README.md
├── daily-tasks/day-10-memory-management/
│   ├── deliverables/
│   │   └── memory-architecture-diagram.md
│   ├── notes/
│   │   ├── garbage-collection-tuning.md
│   │   ├── jvm-memory-architecture.md
│   │   └── string-pool-and-wrapper-cache.md
│   ├── src/
│   │   ├── benchmark/StringConcatBenchmark.java
│   │   ├── demo/IntegerCacheTrapDemo.java
│   │   ├── experiment/HeapOOMSimulation.java, StackOverflowSimulation.java
│   │   └── MemoryLab.java
│   └── README.md
├── daily-tasks/day-11-ai-integration-core-java/
│   ├── deliverables/
│   │   ├── ai-code-review-checklist.md
│   │   └── prompt-comparison.md
│   ├── notes/
│   │   ├── ai-code-review-patterns.md
│   │   └── effective-prompt-engineering.md
│   ├── src/
│   │   ├── model/Course.java, Enrollment.java, Student.java
│   │   ├── service/StudentService.java
│   │   └── StudentManagementApp.java
│   └── README.md
├── daily-tasks/day-12-assessment-1/
│   ├── deliverables/
│   │   ├── assessment-1-rubric.md
│   │   └── warm-up-quiz-answers.md
│   ├── notes/
│   │   ├── assessment-brief.md
│   │   └── core-java-synthesis.md
│   ├── src/
│   │   ├── model/
│   │   ├── service/
│   │   └── AssessmentApp.java
│   └── README.md
├── daily-tasks/day-13-functional-programming/
│   ├── deliverables/
│   │   └── lambda-refactoring-guide.md
│   ├── notes/
│   │   ├── functional-interfaces-deep-dive.md
│   │   ├── lambda-internals-and-scopes.md
│   │   └── method-references-mastery.md
│   ├── src/
│   │   ├── model/Product.java, Category.java
│   │   ├── service/ProductFilterEngine.java
│   │   └── FunctionalProductApp.java
│   └── README.md
├── daily-tasks/day-14-streams-api/
│   ├── notes/
│   │   ├── collectors-cheatsheet.md
│   │   ├── parallel-streams-and-performance.md
│   │   └── stream-pipeline-internals.md
│   ├── src/
│   │   ├── generator/SalesDataGenerator.java
│   │   ├── model/Order.java, OrderItem.java, OrderStatus.java
│   │   ├── SalesAnalytics.java
│   │   └── SalesAnalyticsBenchmark.java
│   └── README.md
├── daily-tasks/day-15-optional-date-time/
│   ├── notes/
│   │   ├── java-time-api-guide.md
│   │   └── optional-best-practices.md
│   ├── src/
│   │   ├── exception/SubscriptionNotFoundException.java
│   │   ├── model/Customer.java, Subscription.java, SubscriptionTier.java
│   │   ├── service/SubscriptionCalculatorService.java, SubscriptionLookupService.java
│   │   └── SubscriptionCalculator.java
│   └── README.md
├── daily-tasks/day-16-concurrency-essentials/
│   ├── deliverables/
│   │   └── timing-comparison.md
│   ├── notes/
│   │   ├── completable-future-guide.md
│   │   └── executors-and-thread-pools.md
│   ├── src/
│   │   ├── model/SupplierQuote.java
│   │   ├── service/CompletablePriceAggregator.java, ExecutorPriceAggregator.java, SequentialAggregator.java
│   │   ├── supplier/SlowSupplier.java, SupplierClient.java
│   │   └── PriceAggregator.java
│   └── README.md
├── daily-tasks/day-17-java-9-21-features/
│   ├── deliverables/
│   │   └── modern-features-breakdown.md
│   ├── notes/
│   │   ├── modern-java-syntax-updates.md
│   │   └── records-and-sealed-classes.md
│   ├── src/
│   │   ├── collection/ImmutableCollectionLab.java
│   │   ├── input/UserInputCleaner.java
│   │   ├── invoice/Invoice.java, InvoiceItem.java, InvoiceTemplateService.java
│   │   ├── shape/Circle.java, Rectangle.java, Shape.java, ShapeCalculator.java, Triangle.java
│   │   └── ModernJavaLab.java
│   └── README.md
├── daily-tasks/day-18-relational-database-concepts/
│   ├── deliverables/
│   │   ├── normalization-worksheet.md
│   │   └── project-er-diagram.md
│   ├── notes/
│   │   ├── database-normalization-1nf-2nf-3nf.md
│   │   └── rdbms-vs-nosql-tradeoffs.md
│   ├── src/
│   │   └── NormalizationSimulator.java
│   └── README.md
├── daily-tasks/day-19-crud-operations/
│   ├── deliverables/
│   │   └── query-execution-results.md
│   ├── notes/
│   │   ├── ddl-vs-dml-fundamentals.md
│   │   └── safe-updates-and-filtering-guide.md
│   ├── sql/
│   │   ├── project-schema.sql, project-seed.sql
│   │   ├── queries.sql, schema.sql, seed.sql
│   ├── src/
│   │   └── DatabaseRunner.java
│   ├── test_runner.py
│   └── README.md
├── daily-tasks/day-20-joins-aggregations/
│   ├── deliverables/
│   │   └── reporting-results.md
│   ├── notes/
│   │   ├── aggregations-group-by-having.md
│   │   └── sql-joins-visual-guide.md
│   ├── sql/
│   │   ├── joins.sql, project-reports.sql
│   │   ├── schema.sql, seed.sql
│   ├── src/
│   │   └── JoinReportsRunner.java
│   ├── test_runner.py
│   └── README.md
├── daily-tasks/day-21-views-indexing-constraints/
│   ├── deliverables/
│   │   ├── constraint-test-results.md
│   │   └── explain-analysis-report.md
│   ├── notes/
│   │   ├── database-constraints-and-views.md
│   │   └── database-indexing-and-explain.md
│   ├── sql/
│   │   ├── constraints.sql, project-constraints.sql
│   ├── src/
│   │   └── ConstraintValidatorRunner.java
│   ├── test_runner.py
│   └── README.md
├── daily-tasks/day-22-transactions/
│   ├── deliverables/
│   │   ├── acid-verification-report.md
│   │   └── two-session-concurrency-drill.md
│   ├── notes/
│   │   ├── acid-properties-and-isolation-levels.md
│   │   └── pessimistic-vs-optimistic-locking.md
│   ├── sql/
│   │   ├── critical-project-transaction.sql
│   │   └── transactions.sql
│   ├── src/
│   │   └── BankTransferSimulation.java
│   ├── test_runner.py
│   └── README.md
├── daily-tasks/day-23-ai-integration-modern-java/
│   ├── deliverables/
│   │   ├── AI-USAGE.md
│   │   └── ai-validation-log.md
│   ├── notes/
│   │   ├── validating-ai-sql-joins-and-aggregations.md
│   │   └── validating-ai-streams-and-functional-code.md
│   ├── sql/
│   │   ├── drill-reports.sql, drill-schema.sql, drill-seed.sql
│   │   └── project-reports-verified.sql, project-verify-seed.sql
│   ├── src/
│   │   ├── model/
│   │   ├── service/
│   │   └── AiValidationRunner.java
│   ├── test_runner.py
│   └── README.md
├── daily-tasks/day-24-assessment-2/
│   ├── deliverables/
│   │   ├── assessment-2-rubric.md
│   │   └── query-verification-report.md
│   ├── notes/
│   │   ├── normalisation-3nf-audit.md
│   │   └── sql-checkpoint-revision-quiz.md
│   ├── sql/
│   │   ├── queries.sql
│   │   ├── schema.sql
│   │   └── seed.sql
│   ├── src/
│   │   └── SqlAssessmentRunner.java
│   ├── test_runner.py
│   └── README.md
├── daily-tasks/day-25-spring-core-concepts/
│   ├── deliverables/
│   │   ├── notification-lab-output.md
│   │   └── project-beans-plan.md
│   ├── notes/
│   │   ├── bean-scopes-lifecycle-and-config.md
│   │   └── ioc-container-and-di-patterns.md
│   ├── src/
│   │   ├── main/java/com/hcl/notification/
│   │   └── test/java/com/hcl/notification/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-26-spring-boot-fundamentals/
│   ├── deliverables/
│   │   ├── auto-config-debug-report.md
│   │   └── profile-verification-log.md
│   ├── notes/
│   │   ├── profiles-and-configuration-properties.md
│   │   └── spring-boot-auto-configuration-and-starters.md
│   ├── src/
│   │   ├── main/java/com/hcl/banking/
│   │   ├── main/resources/ (application.yml, dev, test, prod)
│   │   └── test/java/com/hcl/banking/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-27-rest-design-principles/
│   ├── deliverables/
│   │   ├── bad-endpoints-critique.md
│   │   ├── project-api-design-table.md
│   │   └── school-library-api-design.md
│   ├── notes/
│   │   ├── http-status-codes-playbook.md
│   │   └── rest-principles-methods-and-idempotency.md
│   ├── verify_api_design.py
│   └── README.md
├── daily-tasks/day-28-restful-api-development/
│   ├── deliverables/
│   │   ├── api-verification-report.md
│   │   └── day-28-restful-api.postman_collection.json
│   ├── notes/
│   │   ├── dto-records-entities-and-mapping-layer.md
│   │   └── spring-mvc-controllers-and-mappings.md
│   ├── src/
│   │   ├── main/java/com/hcl/rest/ (books, banking, common)
│   │   ├── main/resources/application.yml
│   │   └── test/java/com/hcl/rest/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-29-restful-api-development/
│   ├── deliverables/
│   │   ├── content-negotiation-and-patch-report.md
│   │   └── day-29-restful-api-part2.postman_collection.json
│   ├── notes/
│   │   ├── content-negotiation-and-produces-consumes.md
│   │   └── patch-nested-resources-and-versioning.md
│   ├── src/
│   │   ├── main/java/com/hcl/rest/ (books, banking, common)
│   │   ├── main/resources/application.yml
│   │   └── test/java/com/hcl/rest/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-30-validation-error-handling/
│   ├── deliverables/
│   │   ├── day-30-validation-error-handling.postman_collection.json
│   │   └── validation-and-error-report.md
│   ├── notes/
│   │   ├── bean-validation-and-custom-validators.md
│   │   └── global-exception-handling-and-problem-detail.md
│   ├── src/
│   │   ├── main/java/com/hcl/validation/ (books, banking, common)
│   │   ├── main/resources/application.yml
│   │   └── test/java/com/hcl/validation/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-31-api-documentation/
│   ├── deliverables/
│   │   ├── api-documentation-report.md
│   │   └── openapi.json
│   ├── notes/
│   │   ├── contract-first-vs-code-first-and-spec-validation.md
│   │   └── openapi-and-springdoc-guide.md
│   ├── src/
│   │   ├── main/java/com/hcl/apidoc/ (books, banking, common, config)
│   │   ├── main/resources/application.yml
│   │   └── test/java/com/hcl/apidoc/
│   ├── pom.xml
│   ├── validate_openapi.py
│   └── README.md
├── daily-tasks/day-32-spring-data-jpa/
│   ├── deliverables/
│   │   └── jpa-persistence-report.md
│   ├── notes/
│   │   ├── flyway-migrations-vs-ddl-auto.md
│   │   └── jpa-entities-and-repositories.md
│   ├── src/
│   │   ├── main/java/com/hcl/jpa/ (books, banking, common)
│   │   ├── main/resources/db/migration/ (V1__init_schema.sql, V2__seed_data.sql)
│   │   ├── main/resources/ (application.yml, application-mysql.yml)
│   │   └── test/java/com/hcl/jpa/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-33-spring-data-jpa-part2/
│   ├── deliverables/
│   │   └── jpa-part2-verification-report.md
│   ├── notes/
│   │   ├── relationships-n-plus-one-and-pagination.md
│   │   └── transactional-rollback-and-optimistic-locking.md
│   ├── src/
│   │   ├── main/java/com/hcl/jpapart2/ (books, banking, common)
│   │   ├── main/resources/db/migration/ (V1__init_schema.sql, V2__seed_data.sql)
│   │   ├── main/resources/ (application.yml, application-mysql.yml)
│   │   └── test/java/com/hcl/jpapart2/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-34-ai-integration-spring-boot/
│   ├── deliverables/
│   │   ├── AI-USAGE.md
│   │   └── ai-review-log.md
│   ├── notes/
│   │   └── reviewing-ai-spring-boot-code.md
│   ├── src/
│   │   ├── main/java/com/hcl/ai/ (members, loans, common)
│   │   ├── main/resources/db/migration/ (V1__init_schema.sql, V2__seed_data.sql)
│   │   ├── main/resources/application.yml
│   │   └── test/java/com/hcl/ai/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-35-project-build-day/
│   ├── deliverables/
│   │   ├── openapi.json
│   │   ├── pair-code-review-checklist.md
│   │   └── pr-review-resolution-log.md
│   ├── notes/
│   │   └── module-6-code-review-guidelines.md
│   ├── src/
│   │   ├── main/java/com/hcl/banking/ (accounts, common, config)
│   │   ├── main/resources/db/migration/ (V1__init_schema.sql, V2__seed_data.sql)
│   │   ├── main/resources/ (application.yml, application-mysql.yml)
│   │   └── test/java/com/hcl/banking/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-36-sprint-3-review/
│   ├── deliverables/
│   │   ├── sprint-3-retrospective.md
│   │   ├── sprint-3-review-demo.md
│   │   └── sprint-4-backlog-plan.md
│   ├── notes/
│   │   └── sprint-review-and-retro-format.md
│   └── README.md
├── daily-tasks/day-37-authentication-authorization/
│   ├── deliverables/
│   │   ├── day-37-security-rbac.postman_collection.json
│   │   └── rbac-verification-report.md
│   ├── notes/
│   │   └── spring-security-filter-chain-and-rbac.md
│   ├── src/
│   │   ├── main/java/com/hcl/security/ (auth, banking, books, security)
│   │   ├── main/resources/db/migration/ (V1__init_schema.sql, V2__seed_data.sql)
│   │   └── test/java/com/hcl/security/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-38-jwt-authentication/
│   ├── deliverables/
│   │   ├── auth-flow-sequence-diagram.md
│   │   ├── day-38-jwt-auth.postman_collection.json
│   │   └── jwt-verification-report.md
│   ├── notes/
│   │   └── jwt-lifecycle-and-idor-prevention.md
│   ├── src/
│   │   ├── main/java/com/hcl/jwt/ (auth, banking, jwt, security)
│   │   ├── main/resources/db/migration/ (V1__init_schema.sql, V2__seed_data.sql)
│   │   └── test/java/com/hcl/jwt/
│   ├── pom.xml
│   └── README.md
├── daily-tasks/day-39-ai-integration-security/
│   ├── deliverables/
│   │   ├── AI-USAGE.md
│   │   └── flaw-hunt-report.md
│   ├── notes/
│   │   └── ai-security-flaw-checklist.md
│   ├── src/
│   │   ├── main/java/com/hcl/secaudit/ (flawhunt, hardened)
│   │   └── test/java/com/hcl/secaudit/
│   ├── pom.xml
│   └── README.md
└── README.md
```

## 🔁 Git Workflow
```bash
git status
git add .
git commit -m "update tasks"
git push origin main
```
