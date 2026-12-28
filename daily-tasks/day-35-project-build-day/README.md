# 📅 Day 35: Project Build Day — Service 1 (Smart Banking Accounts Service)

## 📋 Task Overview
- **Topic:** `Project Build Day — Service 1` (`Consolidation of Module 6`)
- **Module / Sprint:** Week 6, Sprint 3 · Module 6
- **Hands-on / Pair Review Task:** Conduct pair code review against Concept Mandate rows 5–6 and resolve all PR review findings ([pair-code-review-checklist.md](./deliverables/pair-code-review-checklist.md), [pr-review-resolution-log.md](./deliverables/pr-review-resolution-log.md)).
- **Project Task:** Deliver complete Domain Service 1 (`Smart Banking Accounts Service`) unifying RESTful CRUD + JSON/XML negotiation + partial `PATCH` + nested endpoints, Bean Validation + RFC 7807 `ProblemDetail`, OpenAPI 3.0 / Swagger UI (`openapi.json`), Spring Data JPA + Flyway + `JOIN FETCH` pagination + `@Transactional` + `@Version` optimistic locking, and Actuator health checks.
- **Deliverables:** PR review resolution log + [openapi.json](./deliverables/openapi.json) + Service 1 verified suite
- **Git Commit:** `day-35: project-build-day`
- **Done When Criteria:** `Service 1 meets Concept Mandate rows 5–6`

---

## ⚙️ Build, Run & Verification
```bash
# Run full Service 1 Mandate Compliance test suite
mvn test

# Start Service 1 locally (Swagger UI: http://localhost:8080/swagger-ui.html)
mvn spring-boot:run

# Start against MySQL 8
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```
