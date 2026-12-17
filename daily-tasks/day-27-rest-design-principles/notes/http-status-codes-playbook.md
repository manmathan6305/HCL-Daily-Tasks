# HTTP Status Codes Playbook

| Code | Reason Phrase | When to Return | Example |
| :--- | :--- | :--- | :--- |
| `200` | **OK** | Successful `GET`, `PUT`, or `PATCH` returning a body | `GET /api/v1/books/1` returns book JSON |
| `201` | **Created** | Successful `POST` that created a resource; include `Location` header | `POST /api/v1/books` with `Location: /api/v1/books/42` |
| `204` | **No Content** | Successful `DELETE` (or update with empty body) | `DELETE /api/v1/books/42` |
| `400` | **Bad Request** | Malformed JSON, invalid path/query type, missing required header/field | Invalid JSON syntax or non-numeric page size |
| `401` | **Unauthorized** | Missing, expired, or invalid authentication credentials | Missing/expired Bearer JWT |
| `403` | **Forbidden** | Authenticated user lacks permission/role for the resource | Student attempting `DELETE /api/v1/books/5` |
| `404` | **Not Found** | Target resource ID does not exist | `GET /api/v1/books/9999` |
| `409` | **Conflict** | Uniqueness or state conflict | Duplicate ISBN (`isbn` already exists) or transferring from `FROZEN` account |
| `422` | **Unprocessable Entity** | Syntactically valid JSON that violates semantic business rules | `availableCopies > totalCopies` or negative transfer amount |
| `500` | **Internal Server Error** | Unexpected unhandled server failure (never leak stack traces) | Database connection drop |

## Consistent Error Body (RFC 7807 / Problem Details style)
```json
{
  "timestamp": "2026-12-17T10:30:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Book with ISBN 978-0134685991 already exists.",
  "path": "/api/v1/books"
}
```
