# Day 35: Pair Code Review & PR Resolution Log (Service 1)

## 1. PR Review Findings Resolved
| PR Comment # | Layer | Review Finding | Resolution Applied | Verified By |
| :-: | :--- | :--- | :--- | :--- |
| **#1** | Web / Pagination | Spring Data `PageImpl` serialization warning (`Serializing PageImpl instances as-is is not supported`) | Enabled `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)` on `SmartBankingService1Application` | `Service1MandateComplianceTest` (`$.page.totalElements`) |
| **#2** | Controller / Content Neg. | `Accept: application/xml` needed alongside JSON on Service 1 endpoints | Added `jackson-dataformat-xml` and `produces`/`consumes` (`application/json`, `application/xml`) | `Service1MandateComplianceTest` (`Accept: application/xml`) |
| **#3** | JPA / Performance | `CustomerEntity` & `BranchEntity` on `AccountEntity` must not cause N+1 queries | Kept `FetchType.LAZY` + added `JOIN FETCH a.customer JOIN FETCH a.branch` with explicit `countQuery` | Hibernate `Statistics` (`<= 2` SQL statements) |
| **#4** | Exception Handling | Spring Boot `problemdetails.enabled=true` shadowed custom `fieldErrors` | Annotated `GlobalExceptionHandler` with `@Order(Ordered.HIGHEST_PRECEDENCE)` | `Service1MandateComplianceTest` (`400` with `fieldErrors`) |
| **#5** | Concurrency / ACID | Transfers need both `@Transactional` rollback and optimistic lock protection | Added `@Transactional` + `@Version` on `AccountEntity` + `CHECK (balance >= 0.00)` | `Service1MandateComplianceTest` (rollback + `ObjectOptimisticLockingFailureException`) |

---

## 2. Final Verification Summary
- **`mvn -B -o test`** (`Service1MandateComplianceTest`): `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **OpenAPI 3.0 Spec**: Exported to [openapi.json](./openapi.json), Swagger UI at `/swagger-ui.html`, Actuator health `UP` at `/actuator/health`.
