# Day 27 Hands-On Task: School Library REST API Design

## 1. Resource Model
- **Books** (`/api/v1/books`): Catalog of library titles, ISBNs, stock counts.
- **Members** (`/api/v1/members`): Students and faculty registered in the library.
- **Loans** (`/api/v1/loans`, plus nested `/api/v1/members/{memberId}/loans`): Borrowed book records with due dates and return status.
- **Reservations** (`/api/v1/reservations`): Hold queue when a book has 0 available copies.

---

## 2. School Library API Design Table

| Resource | Method | URL | Request Params / Body | Response Payload | Success Status | Error Statuses |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Books | `GET` | `/api/v1/books` | Query: `title`, `author`, `category`, `available` | `List<BookResponse>` | `200 OK` | `400`, `500` |
| Books | `GET` | `/api/v1/books/{bookId}` | Path: `bookId` | `BookResponse` + HATEOAS `_links` | `200 OK` | `404`, `500` |
| Books | `POST` | `/api/v1/books` | Body: `CreateBookRequest` | `BookResponse` + `Location` header | `201 Created` | `400`, `401`, `403`, `409`, `422` |
| Books | `PUT` | `/api/v1/books/{bookId}` | Path: `bookId`, Body: `UpdateBookRequest` | `BookResponse` | `200 OK` | `400`, `401`, `403`, `404`, `409`, `422` |
| Books | `PATCH` | `/api/v1/books/{bookId}` | Path: `bookId`, Body: `PatchBookRequest` | `BookResponse` | `200 OK` | `400`, `401`, `403`, `404`, `422` |
| Books | `DELETE` | `/api/v1/books/{bookId}` | Path: `bookId` | Empty body | `204 No Content` | `401`, `403`, `404`, `409` |
| Members | `GET` | `/api/v1/members` | Query: `role`, `department` | `List<MemberResponse>` | `200 OK` | `401`, `403`, `500` |
| Members | `GET` | `/api/v1/members/{memberId}` | Path: `memberId` | `MemberResponse` | `200 OK` | `401`, `403`, `404` |
| Members | `POST` | `/api/v1/members` | Body: `CreateMemberRequest` | `MemberResponse` + `Location` header | `201 Created` | `400`, `409`, `422` |
| Loans | `GET` | `/api/v1/members/{memberId}/loans` | Path: `memberId`, Query: `status` | `List<LoanResponse>` | `200 OK` | `401`, `404` |
| Loans | `POST` | `/api/v1/loans` | Body: `{ memberId, bookId, dueDate }` | `LoanResponse` + `Location` header | `201 Created` | `400`, `404`, `409`, `422` |
| Loans | `PATCH` | `/api/v1/loans/{loanId}` | Path: `loanId`, Body: `{ status: "RETURNED" }` | `LoanResponse` | `200 OK` | `400`, `404`, `409` |
| Reservations | `POST` | `/api/v1/reservations` | Body: `{ memberId, bookId }` | `ReservationResponse` + `Location` | `201 Created` | `400`, `404`, `409` |
| Reservations | `DELETE` | `/api/v1/reservations/{reservationId}` | Path: `reservationId` | Empty body | `204 No Content` | `401`, `403`, `404` |

---

## 3. Sample HATEOAS-Aware Book Representation
```json
{
  "id": 101,
  "isbn": "978-0134685991",
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "availableCopies": 3,
  "_links": {
    "self": { "href": "/api/v1/books/101" },
    "collection": { "href": "/api/v1/books" },
    "loans": { "href": "/api/v1/loans?bookId=101" }
  }
}
```
