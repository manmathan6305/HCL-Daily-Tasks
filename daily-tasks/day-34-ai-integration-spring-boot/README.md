# 📅 Day 34: AI Integration (Spring Boot)

## 📋 Task Overview
- **Topic:** `AI Integration (Spring Boot)` (`Generating controllers, DTOs, repositories with Copilot; reviewing AI output for REST violations and missing validations`)
- **Module / Sprint:** Week 6, Sprint 3 · Module 6
- **Daily Hands-on Task:** Generate a Library Members CRUD module from one prompt, review it against the 7-point REST + validation + JPA checklist, and fix **7 violations** (`/api/v1/members`).
- **Project Task:** Generate Smart Banking Module 2 (`Loans`: `/api/v1/loans`, `/api/v1/customers/{customerId}/loans`), review and fix 7 violations (DTOs, validation, status codes, pagination, `JOIN FETCH`, constructor DI, `@Transactional` atomic disbursement), and log them in [AI-USAGE.md](./deliverables/AI-USAGE.md).
- **Deliverables:** [AI-USAGE.md](./deliverables/AI-USAGE.md) + [ai-review-log.md](./deliverables/ai-review-log.md)
- **Git Commit:** `day-34: ai-integration-spring-boot`
- **Done When Criteria:** `>= 5 violations found and fixed` (7 fixed in Members Lab + 7 fixed in Loans Module 2)

---

## ⚙️ Build & Verification
```bash
mvn test
mvn spring-boot:run
```
