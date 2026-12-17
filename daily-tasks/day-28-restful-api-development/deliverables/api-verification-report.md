# Day 28: RESTful API Verification Report

## 1. Automated MockMvc Integration Tests (`mvn -o package`)
- `AccountControllerTest`: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
  - Filters accounts via `@RequestParam` (`branchCode`, `status`) and confirms `internalRiskScore` is not exposed.
  - Verifies `POST` (`201 Created` + `Location` header), `PUT` (`200 OK`), `PATCH` (`200 OK`), `DELETE` (`204 No Content`), and subsequent `GET` (`404 Not Found`).
  - Verifies `422 Unprocessable Entity` on negative `initialDeposit` and `409 Conflict` when deleting non-zero-balance account `ACC10001`.
- `BookControllerTest`: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
  - Verifies query param filtering (`author`, `available`) and confirms `internalCatalogNotes` is not exposed.
  - Verifies `POST` (`201 Created` + `Location: .../api/v1/books/5`), `GET` (`200 OK`), `PUT` (`200 OK`), `PATCH` (`200 OK`), `DELETE` (`204 No Content`), and subsequent `GET` (`404 Not Found`).
  - Verifies `409 Conflict` on duplicate ISBN and `422 Unprocessable Entity` when `availableCopies > totalCopies`.
- Total: `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).

---

## 2. Live HTTP Endpoint Probes (`http://localhost:8080`)
```text
GET /api/v1/books?author=Joshua&available=true -> 200 [{"id":1,"isbn":"978-0134685991","title":"Effective Java","author":"Joshua Bloch","category":"Java","totalCopies":5,"availableCopies":3,"available":true}]
POST /api/v1/books -> 201 Location=http://localhost:8080/api/v1/books/5
DELETE /api/v1/books/5 -> 204
POST /api/v1/accounts -> 201 Location=http://localhost:8080/api/v1/accounts/ACC10005
PATCH /api/v1/accounts/ACC10005 -> 200 {"accountNumber":"ACC10005","customerId":"CUST005","branchCode":"BR002","accountType":"SAVINGS","balance":0.00,"status":"FROZEN","openedDate":"2026-12-17"}
DELETE /api/v1/accounts/ACC10005 -> 204
```
