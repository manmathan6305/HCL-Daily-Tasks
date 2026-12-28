# Reviewing AI-Generated Spring Boot Code: The 7-Point Checklist

When using Copilot or an LLM to scaffold a Spring Boot CRUD module, always audit the generated code against these 7 checks before accepting it:

1. **Entities vs DTOs**: Never return or accept `@Entity` classes in controllers (`open-in-view=false` causes lazy-loading failures, and internal fields like `version` or `internalNotes` leak). Always map to Java 21 DTO `record`s.
2. **RESTful URIs**: Reject verbs like `/createMember`, `/getLoansByCustomer`, or `/disburseLoan`. Use plural nouns (`/api/v1/members`, `/api/v1/loans`, `/api/v1/customers/{id}/loans`) + HTTP verbs (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`).
3. **HTTP Status Codes**:
   - `POST` -> `201 Created` + `Location` header (not `200 OK`)
   - `DELETE` -> `204 No Content` (not `200 OK`)
   - Validation error -> `400 Bad Request` (`ProblemDetail` with `fieldErrors`)
   - Missing resource -> `404 Not Found` (not `500`)
   - Duplicate/version conflict -> `409 Conflict`
   - Business rule violation -> `422 Unprocessable Entity`
4. **Bean Validation**: Ensure `@Valid` on `@RequestBody`, `@Validated` on controller classes for `@PathVariable`/`@RequestParam`, and explicit constraints (`@NotBlank`, `@Pattern`, `@DecimalMin`, `@Email`).
5. **Constructor Injection**: Replace `@Autowired` field injection with `private final` dependencies injected via constructor.
6. **Pagination & N+1 Prevention**: Replace `findAll()` returning `List<...>` with `Pageable` + `JOIN FETCH` + `countQuery` returning `Page<DtoResponse>` (and configure `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)`).
7. **Transaction Boundaries & Concurrency**: Ensure writes use `@Transactional`, reads use `@Transactional(readOnly = true)`, and concurrency-sensitive entities carry `@Version`.
