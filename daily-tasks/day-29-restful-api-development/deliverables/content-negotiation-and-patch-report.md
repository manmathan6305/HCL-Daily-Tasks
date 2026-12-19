# Day 29: Content Negotiation, Partial `PATCH` & Nested Resources Verification Report

## 1. Automated MockMvc Integration Tests (`mvn -o package`)
- `AccountModulePart2Test`: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`
  - Verifies `Accept: application/xml` on `GET /api/v1/accounts/ACC10001` (`Content-Type: application/xml`).
  - Verifies partial `PATCH /api/v1/accounts/ACC10001` updates `branchCode` while preserving `status` and `balance`.
  - Verifies nested `GET /api/v1/customers/CUST001/accounts`, `GET /api/v1/accounts/ACC10001/transactions` (XML), `POST /api/v1/accounts/ACC10001/transactions` (`201 Created` + `Location`), and `409 Conflict` on overdraft.
- `BookContentNegotiationAndPatchTest`: `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
  - Verifies `Accept: application/json` vs `Accept: application/xml` on `/api/v1/books/1` and `/api/v1/books`.
  - Verifies partial `PATCH /api/v1/books/1` updates `availableCopies` while leaving `isbn`, `title`, `author`, and `totalCopies` intact.
  - Verifies nested `GET` and `POST /api/v1/authors/1/books` (`201` + `Location` + XML response), `404` for unknown author, and `X-API-Version: 2` header versioning.
- Total: `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).

---

## 2. Live HTTP Probes (`http://localhost:8080`)
```text
JSON -> 200 Content-Type=application/json {"id":1,"authorId":1,"isbn":"978-0134685991","title":"Effective Java","author":"Joshua Bloch","category":"Java","totalCopies":5,"availableCopies":3,"available":true}
XML -> 200 Content-Type=application/xml <BookResponse><id>1</id><authorId>1</authorId><isbn>978-0134685991</isbn><title>Effective Java</title><author>Joshua Bloch</author><category>Java</category><totalCopies>5</totalCopies><availableCopies>3</availableCopies><available>true</available></BookResponse>
V2 -> 200 {"apiVersion":"v2","id":1,"isbn":"978-0134685991","title":"Effective Java","category":"Java","totalCopies":5,"availableCopies":3,"available":true,"authorDetails":{"id":1,"name":"Joshua Bloch","country":"USA","focusArea":"Core Java & API Design"},"authorBooksUri":"/api/v1/authors/1/books"}
PATCH book -> 200 {"id":1,"authorId":1,"isbn":"978-0134685991","title":"Effective Java","author":"Joshua Bloch","category":"Java","totalCopies":5,"availableCopies":1,"available":true}
GET /authors/1/books -> 200 [{"id":1,"authorId":1,"isbn":"978-0134685991","title":"Effective Java","author":"Joshua Bloch","category":"Java","totalCopies":5,"availableCopies":1,"available":true},{"id":2,"authorId":1,"isbn":"978-0321336781","title":"Java Puzzlers","author":"Joshua Bloch","category":"Java","totalCopies":3,"availableCopies":2,"available":true}]
POST /accounts/ACC10001/transactions (XML) -> 201 Location=http://localhost:8080/api/v1/accounts/ACC10001/transactions/TXN5003 <TransactionResponse><transactionId>TXN5003</transactionId><accountNumber>ACC10001</accountNumber><txnType>DEBIT</txnType><channel>UPI</channel><amount>5000.00</amount><balanceAfter>120000.00</balanceAfter><txnTimestamp>2026-12-19T05:18:12.436878200Z</txnTimestamp><description>Utility bill</description></TransactionResponse>
```
