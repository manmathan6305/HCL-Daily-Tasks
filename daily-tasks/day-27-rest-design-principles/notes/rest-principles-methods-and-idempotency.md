# REST Principles: Resources, Methods, Idempotency & Statelessness

## 1. Resources vs Actions
REST models **nouns (resources)** manipulated via uniform HTTP **verbs (methods)**, never RPC action URLs:
- Bad: `GET /deleteBook?id=5`, `POST /createCustomer`, `GET /getAccountBalance`
- Good: `DELETE /api/v1/books/5`, `POST /api/v1/customers`, `GET /api/v1/accounts/ACC1001`

### Naming & URI Rules
1. **Plural nouns** for collections (`/api/v1/books`, `/api/v1/accounts`).
2. **Lowercase kebab-case** for multi-word segments (`/api/v1/loan-requests`).
3. **Max 2 levels of nesting** (`/api/v1/accounts/{accountNumber}/transactions`). Beyond 2 levels, promote the sub-resource to a top-level collection.
4. **Path versioning** (`/api/v1/...`) for breaking contract evolution.
5. **Query parameters** for filtering, sorting, and pagination (`?status=ACTIVE&page=0&size=20`).

---

## 2. HTTP Methods: Safety & Idempotency Matrix

| Method | Semantics | Safe? | Idempotent? | Typical Success Status |
| :--- | :--- | :---: | :---: | :--- |
| `GET` | Retrieve a resource or collection | Yes | Yes | `200 OK` |
| `POST` | Create a new resource (or trigger non-idempotent command) | No | No | `201 Created` (+ `Location` header) |
| `PUT` | Full replacement of an existing resource | No | Yes | `200 OK` (or `204 No Content`) |
| `PATCH` | Partial update of specific resource fields | No | No* | `200 OK` (or `204 No Content`) |
| `DELETE` | Remove a resource | No | Yes | `204 No Content` |

*\*`PATCH` can be implemented idempotently (e.g., `status = FROZEN`), though HTTP does not guarantee it for relative patches (e.g., `increment`).*

---

## 3. Statelessness & HATEOAS Awareness
- **Statelessness**: Every HTTP request carries all context (JWT/Bearer token, headers, parameters) needed to process it; the server stores **zero** conversational session state between requests. This enables horizontal scaling behind load balancers.
- **HATEOAS (Hypermedia as the Engine of Application State)**: Responses can include `_links` (`self`, `transactions`, `freeze`) so clients discover valid next state transitions dynamically rather than hardcoding URLs.
