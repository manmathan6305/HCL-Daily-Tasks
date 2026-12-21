# Day 30: Validation & Error Handling Verification Report

## 1. Automated MockMvc Integration Tests (`mvn -B -o test`)
- **`BankingValidationAndErrorHandlingTest`**: `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0`
  - Verifies valid FD account opening (`201 Created` + `Location` header).
  - Verifies `@ValidAccountOpening` rejects FD opening deposits below `10000.00` alongside pattern/email violations (`400 Bad Request` RFC 7807 `ProblemDetail` with `fieldErrors` for `customerId`, `branchCode`, `initialDeposit`, and `ownerEmail`).
  - Verifies `@Pattern` validation on `@PathVariable` (`accountNumber` and `customerId`) returns `400 Bad Request` `ProblemDetail` with `fieldErrors`.
  - Verifies invalid enum values (`CRYPTO_VAULT`) return `400 Bad Request` (`Malformed Request Body`), never `500`.
  - Verifies dormant account transactions and overdraft debits return `422 Unprocessable Entity` (`Business Rule Violation`).
  - Verifies `@DistinctTransferAccounts` rejects self-transfers (`ACC10001 -> ACC10001`) with `fieldErrors` on `destinationAccountNumber`, and valid transfers (`ACC10001 -> ACC10003`) return `201 Created` with updated balances.
- **`BookValidationAndErrorHandlingTest`**: `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`
  - Verifies valid book creation (`201 Created` + `Location`).
  - Verifies `@ValidIsbn`, `@ValidCopyCounts`, `@Size`, `@Email`, and `@Future` return `400 Bad Request` `ProblemDetail` with structured `fieldErrors`.
  - Verifies duplicate ISBN returns `409 Conflict` `ProblemDetail`.
  - Verifies negative path ID (`-1`), non-numeric path ID (`abc`), short query filter (`?title=a`), malformed JSON body, and missing ID (`9999`) return `400` / `404` `ProblemDetail`, never `500`.
  - Verifies `PATCH` copy-count rule (`availableCopies > totalCopies`) returns `400 Bad Request` `ProblemDetail`.
  - Verifies `ValidationGroups.OnCreate` vs `ValidationGroups.OnUpdate` on `/api/v1/books/groups`.
- **Total**: `Tests run: 13, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
