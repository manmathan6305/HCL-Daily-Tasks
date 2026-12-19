# Partial Updates (`PATCH`), Nested Resources & API Versioning

## 1. `PUT` vs `PATCH` Semantics
| Aspect | `PUT /api/v1/books/{id}` | `PATCH /api/v1/books/{id}` |
| :--- | :--- | :--- |
| **Intent** | Full resource replacement | Partial field modification |
| **Omitted fields** | Treated as missing/null (`400 Bad Request` or overwritten) | Preserved untouched on existing entity |
| **Example** | Replace title, author, isbn, category, total & available copies | Update only `availableCopies: 1` or `branchCode: "BR002"` |

---

## 2. Nested Resources (Max 2 Levels)
Nested URIs express parent-child ownership cleanly:
- `GET /api/v1/authors/{authorId}/books` -> lists books authored by `{authorId}` (`404` if author missing).
- `POST /api/v1/authors/{authorId}/books` -> creates a book scoped under `{authorId}` (`201 Created` + `Location: /api/v1/books/{id}`).
- `GET /api/v1/accounts/{accountNumber}/transactions` -> lists ledger entries for `{accountNumber}`.
- `POST /api/v1/accounts/{accountNumber}/transactions` -> records a `CREDIT`/`DEBIT` entry on `{accountNumber}`.
- `GET /api/v1/customers/{customerId}/accounts` -> lists accounts owned by `{customerId}`.

---

## 3. API Versioning Options Compared
1. **URI Path Versioning (Default in this repo)**: `/api/v1/books`, `/api/v2/books` — cache-friendly, explicit in browser/Postman, zero hidden header magic.
2. **Custom Header Versioning (Demonstrated on `BookController#getBookV2`)**: `X-API-Version: 2` on `/api/v1/books/{id}` — keeps URIs clean while routing to `BookV2Response`.
3. **Query Parameter Versioning**: `/api/books?version=2` — easy to test, slightly pollutes query parameters.
4. **Media Type / Accept Header Versioning**: `Accept: application/vnd.hcl.v2+json` — most RESTful purist approach, harder for casual consumers.
