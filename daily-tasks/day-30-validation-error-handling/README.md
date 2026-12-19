# 📅 Day 30: Validation & Error Handling

## 📋 Task Overview
- **Topic:** `Validation & Error Handling`
- **Module / Sprint:** Week 5, Sprint 3 · Module 6
- **Daily Hands-on Task:** Add Jakarta Bean Validation (`@NotBlank`, `@Size`, `@Min`, `@Positive`, `@Email`, `@Future`, `@Valid`, `@Validated`), custom `@ValidIsbn` and `@ValidCopyCounts` validators, `ValidationGroups` (`OnCreate` / `OnUpdate`), and a global `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` (`400 Bad Request` with `fieldErrors`, never `500`) on the Books API.
- **Project Task:** Harden the Smart Banking Accounts, Customer Accounts, Transactions, and Transfers endpoints with DTO & path/query validation, custom cross-field constraints (`@ValidAccountOpening`, `@DistinctTransferAccounts`), and standardized RFC 7807 `ProblemDetail` responses (`400` / `404` / `409` / `422`).
- **Deliverables:** [validation-and-error-report.md](./deliverables/validation-and-error-report.md) + [day-30-validation-error-handling.postman_collection.json](./deliverables/day-30-validation-error-handling.postman_collection.json)
- **Git Commit:** `day-30: validation-error-handling`
- **Done When Criteria:** `Invalid input always returns 400 with field-level ProblemDetail errors, never 500`

---

## 🏗️ Architecture & Project Structure
```text
day-30-validation-error-handling/
├── deliverables/
│   ├── day-30-validation-error-handling.postman_collection.json
│   └── validation-and-error-report.md
├── notes/
│   ├── bean-validation-and-custom-validators.md
│   └── global-exception-handling-and-problem-detail.md
├── src/
│   ├── main/
│   │   ├── java/com/hcl/validation/
│   │   │   ├── banking/                             # Accounts, Transactions & Transfers with validation
│   │   │   ├── books/                               # Books API + @ValidIsbn, @ValidCopyCounts, Groups
│   │   │   ├── common/                              # GlobalExceptionHandler (RFC 7807 ProblemDetail)
│   │   │   └── ValidationApplication.java
│   │   └── resources/application.yml
│   └── test/java/com/hcl/validation/
│       ├── BankingValidationAndErrorHandlingTest.java
│       └── BookValidationAndErrorHandlingTest.java
├── pom.xml
└── README.md
```

---

## ⚙️ Build, Run & Verification
```bash
# Run MockMvc validation & RFC 7807 ProblemDetail integration tests
mvn test

# Start the server on http://localhost:8080
mvn spring-boot:run
```
