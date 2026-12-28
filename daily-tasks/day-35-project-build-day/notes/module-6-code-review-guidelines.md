# Spring Boot Layer Code Review Guidelines (Concept Mandate Rows 5–6)

## 1. Controller Layer
- Plural noun URIs (`/api/v1/accounts`, `/api/v1/accounts/{accountNumber}/transactions`, `/api/v1/customers/{customerId}/accounts`, `/api/v1/transfers`).
- Proper status codes: `200`, `201` + `Location`, `204`, `400`, `404`, `409`, `422`.
- Content negotiation (`produces`/`consumes` JSON & XML) and pagination (`Pageable`, `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)`).
- `@Validated` on controller + `@Valid` on `@RequestBody` + `@Tag`, `@Operation`, `@ApiResponses` for Swagger UI.

## 2. DTO & Validation Layer
- Immutable Java 21 `record`s for requests and responses — zero entity exposure.
- Standard Bean Validation (`@NotBlank`, `@Pattern`, `@DecimalMin`, `@Email`) + custom cross-field constraints (`@ValidAccountOpening`, `@DistinctTransferAccounts`).
- `@Schema` descriptions & realistic examples on every DTO field.

## 3. Service & Transaction Layer
- Strict constructor injection (`private final`).
- `@Transactional(readOnly = true)` on queries; `@Transactional` on multi-step writes (`transfer`, `recordTransaction`).
- Domain exceptions (`ResourceNotFoundException`, `BusinessRuleViolationException`, `InvalidInputException`) mapped centrally in `@RestControllerAdvice` (`GlobalExceptionHandler`) to RFC 7807 `ProblemDetail`.

## 4. Repository & Schema Layer
- Flyway versioned migrations (`V1__init_schema.sql`, `V2__seed_data.sql`) + `spring.jpa.hibernate.ddl-auto=validate`.
- `open-in-view=false` + `JOIN FETCH` with explicit `countQuery` to guarantee zero N+1 queries.
- `@Version` optimistic locking on concurrent balances + SQL `CHECK (balance >= 0.00)`.
