# 📅 Day 28: RESTful API Development — Part 1

## 📋 Task Overview
- **Topic:** `RESTful API Development — Part 1`
- **Module / Sprint:** Week 5, Sprint 3 · Module 6
- **Daily Hands-on Task:** Build a Books API with in-memory storage: CRUD endpoints, search with query params, `201` + `Location` on create, `204` on delete; test with Postman.
- **Project Task:** Implement the controllers + DTO records for your first domain module (`Smart Banking Accounts` with in-memory service).
- **Deliverables:** `Postman collection` ([day-28-restful-api.postman_collection.json](./deliverables/day-28-restful-api.postman_collection.json) + [api-verification-report.md](./deliverables/api-verification-report.md))
- **Git Commit:** `day-28: restful-api-development`
- **Done When Criteria:** `Correct verbs and status codes for every endpoint`

---

## 🏗️ Architecture & Project Structure
```text
day-28-restful-api-development/
├── deliverables/
│   ├── api-verification-report.md                 # MockMvc & live HTTP endpoint verification log
│   └── day-28-restful-api.postman_collection.json # Postman v2.1 collection (Books + Banking Accounts)
├── notes/
│   ├── dto-records-entities-and-mapping-layer.md  # Java 21 DTO records vs entities, mapper isolation
│   └── spring-mvc-controllers-and-mappings.md     # @RestController, @PathVariable, @RequestParam, Location
├── src/
│   ├── main/
│   │   ├── java/com/hcl/rest/
│   │   │   ├── banking/                           # Project Module 1: Smart Banking Accounts
│   │   │   │   ├── controller/AccountController.java
│   │   │   │   ├── dto/ (Create, Update, Patch, Response records)
│   │   │   │   ├── mapper/AccountMapper.java
│   │   │   │   ├── model/ (AccountEntity, AccountStatus, AccountType)
│   │   │   │   ├── repository/InMemoryAccountRepository.java
│   │   │   │   └── service/AccountService.java
│   │   │   ├── books/                             # Hands-On Lab: Books CRUD & Search API
│   │   │   │   ├── controller/BookController.java
│   │   │   │   ├── dto/ (Create, Update, Patch, Response records)
│   │   │   │   ├── mapper/BookMapper.java
│   │   │   │   ├── model/BookEntity.java
│   │   │   │   ├── repository/InMemoryBookRepository.java
│   │   │   │   └── service/BookService.java
│   │   │   ├── common/                            # Shared REST exception handling (@RestControllerAdvice)
│   │   │   └── RestfulApiApplication.java
│   │   └── resources/application.yml
│   └── test/java/com/hcl/rest/
│       ├── AccountControllerTest.java
│       └── BookControllerTest.java
├── pom.xml
└── README.md
```

---

## ⚙️ Build, Run & Verification
```bash
# Run MockMvc integration tests for Books API & Smart Banking Accounts API
mvn test

# Start the REST API server on http://localhost:8080
mvn spring-boot:run
```
