# 📅 Day 29: RESTful API Development — Part 2

## 📋 Task Overview
- **Topic:** `RESTful API Development — Part 2`
- **Module / Sprint:** Week 5, Sprint 3 · Module 6
- **Daily Hands-on Task:** Extend the Books API: support JSON and XML responses via `Accept` header, add `PATCH` for partial update, add nested `/authors/{id}/books`.
- **Project Task:** Complete all endpoints of your first domain module (`Smart Banking Accounts`), including a `PATCH` and nested resources (`/accounts/{accountNumber}/transactions`, `/customers/{customerId}/accounts`).
- **Deliverables:** `Updated Postman collection` ([day-29-restful-api-part2.postman_collection.json](./deliverables/day-29-restful-api-part2.postman_collection.json) + [content-negotiation-and-patch-report.md](./deliverables/content-negotiation-and-patch-report.md))
- **Git Commit:** `day-29: restful-api-development`
- **Done When Criteria:** `PATCH is partial; content negotiation works`

---

## 🏗️ Architecture & Project Structure
```text
day-29-restful-api-development/
├── deliverables/
│   ├── content-negotiation-and-patch-report.md      # MockMvc & live JSON/XML/PATCH verification
│   └── day-29-restful-api-part2.postman_collection.json # Updated Postman v2.1 collection
├── notes/
│   ├── content-negotiation-and-produces-consumes.md # Accept header, Jackson XML, produces/consumes
│   └── patch-nested-resources-and-versioning.md     # Partial PATCH, nested URIs, versioning options
├── src/
│   ├── main/
│   │   ├── java/com/hcl/rest/
│   │   │   ├── banking/                             # Project Module 1 (Accounts + Transactions + Customers)
│   │   │   ├── books/                               # Hands-On Lab (Books + Authors + V2 header mapping)
│   │   │   ├── common/                              # Shared REST exception handling
│   │   │   └── RestfulApiPart2Application.java
│   │   └── resources/application.yml
│   └── test/java/com/hcl/rest/
│       ├── AccountModulePart2Test.java
│       └── BookContentNegotiationAndPatchTest.java
├── pom.xml
└── README.md
```

---

## ⚙️ Build, Run & Verification
```bash
# Run MockMvc integration tests (JSON/XML negotiation, partial PATCH, nested endpoints)
mvn test

# Start the server on http://localhost:8080
mvn spring-boot:run
```
