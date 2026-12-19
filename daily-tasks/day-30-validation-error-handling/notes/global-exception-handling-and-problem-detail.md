# Global Exception Handling (`@RestControllerAdvice`) & RFC 7807 `ProblemDetail`

## 1. Why RFC 7807 `ProblemDetail`?
Spring Framework 6 / Spring Boot 3 natively implements **RFC 7807 / RFC 9457 (`application/problem+json`)** via `org.springframework.http.ProblemDetail` (enabled in `application.yml` with `spring.mvc.problemdetails.enabled: true`).

Standard payload shape returned by `GlobalExceptionHandler`:
```json
{
  "type": "https://api.hcl-banking.local/problems/validation-error",
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more request fields failed validation.",
  "instance": "/api/v1/accounts",
  "timestamp": "2026-12-19T05:57:00Z",
  "fieldErrors": [
    {
      "field": "initialDeposit",
      "rejectedValue": 5000.00,
      "message": "FD accounts require an initialDeposit of at least 10000.00."
    }
  ]
}
```

---

## 2. Exception-to-HTTP Status Mapping
Every client-input error is mapped deterministically in `GlobalExceptionHandler` so invalid input **never** leaks a `500 Internal Server Error` or stack trace:

| Exception | HTTP Status | Problem `type` Slug | When Triggered |
| :--- | :--- | :--- | :--- |
| `MethodArgumentNotValidException` | `400 Bad Request` | `validation-error` | `@Valid` / `@Validated` fails on `@RequestBody` DTO |
| `ConstraintViolationException` / `HandlerMethodValidationException` | `400 Bad Request` | `constraint-violation` | `@Validated` fails on `@PathVariable` / `@RequestParam` |
| `HttpMessageNotReadableException` | `400 Bad Request` | `malformed-json` | Broken JSON, missing body, or invalid `Enum` / date format |
| `MethodArgumentTypeMismatchException` | `400 Bad Request` | `type-mismatch` | Non-numeric `{id}` or invalid enum query param |
| `MissingServletRequestParameterException` | `400 Bad Request` | `missing-parameter` | Required `@RequestParam` omitted |
| `InvalidInputException` | `400 Bad Request` | `invalid-input` | Empty `PATCH` payload or invalid partial state |
| `ResourceNotFoundException` | `404 Not Found` | `resource-not-found` | Missing Book, Account, or Customer |
| `DuplicateResourceException` | `409 Conflict` | `resource-conflict` | Duplicate ISBN |
| `BusinessRuleViolationException` | `422 Unprocessable Entity` | `business-rule-violation` | Overdraft, dormant/frozen account, non-zero close/delete |
