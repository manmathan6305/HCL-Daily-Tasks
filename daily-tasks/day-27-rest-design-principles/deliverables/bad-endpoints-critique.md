# Day 27 Hands-On Task: Critique & Fix of 10 Badly Designed Endpoints

| # | Badly Designed Endpoint | What Is Wrong (Violations) | Fixed RESTful Design | Success Status |
| :---: | :--- | :--- | :--- | :--- |
| 1 | `GET /deleteBook?id=5` | Uses safe/idempotent `GET` for destructive mutation (CSRF & crawler hazard), verb `deleteBook` in path, query param instead of path ID, unversioned. | `DELETE /api/v1/books/5` | `204 No Content` |
| 2 | `POST /getAllBooks` | Uses non-idempotent `POST` for a read-only query, verb `getAllBooks` in URI, breaks HTTP caching, unversioned. | `GET /api/v1/books` | `200 OK` |
| 3 | `GET /createMember?name=Alice&email=a@school.edu` | Mutates server state via `GET`, puts PII in URL query string (logged in proxies/browser history), RPC verb `createMember`. | `POST /api/v1/members` (JSON body) | `201 Created` + `Location` |
| 4 | `PUT /api/book/update/12` | Singular noun `book`, verb `update` in path, unversioned, and if only updating availability/copies `PUT` forces sending the whole object. | `PUT /api/v1/books/12` (full) or `PATCH /api/v1/books/12` (partial) | `200 OK` |
| 5 | `POST /api/v1/books/12/returnBook` -> `200 OK` | Verb `returnBook` in URI; returning a loan updates a `loan` resource state rather than running an RPC on `books`. | `PATCH /api/v1/loans/{loanId}` with `{"status": "RETURNED"}` | `200 OK` |
| 6 | `DELETE /api/v1/books/999` -> `200 OK {"deleted": false}` | Returns `200 OK` for a missing resource instead of `404 Not Found`; successful delete should return `204 No Content`, not a custom boolean wrapper. | `DELETE /api/v1/books/999` | `204 No Content` (or `404 Not Found` if missing) |
| 7 | `POST /api/v1/books` -> `200 OK` (no `Location`) | Creating a resource must return `201 Created` with a `Location` header pointing to `/api/v1/books/{id}`, not `200 OK`. | `POST /api/v1/books` | `201 Created` + `Location: /api/v1/books/{id}` |
| 8 | `GET /api/v1/schools/1/departments/4/teachers/9/books/12/reviews` | Over-nested 5-level hierarchy couples client to internal DB join paths and creates brittle URLs. | `GET /api/v1/books/12/reviews` (max 2 levels) | `200 OK` |
| 9 | `POST /api/v1/members` (duplicate email) -> `200 OK {"error": "Email exists"}` | Masks conflict as `200 OK`; breaks HTTP client error handling and semantic status codes. | `POST /api/v1/members` | `409 Conflict` |
| 10 | `GET /api/v1/BookSearch?book_title=Java` | PascalCase/snake_case inconsistency, action noun `BookSearch` instead of filtering on collection resource. | `GET /api/v1/books?title=Java` | `200 OK` |
