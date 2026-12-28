# Day 34: AI Review Log — Hands-On Lab (`Library Members`) & Project Module 2 (`Loans`)

## 1. Hands-On Lab Audit: `Library Members` (`/api/v1/members`) — 7 Issues Fixed
Prompted Copilot to generate a full CRUD module for `Library Members` from a single prompt, audited it against the Spring Boot REST + Validation checklist, and fixed 7 violations:

| # | AI Defect Found | Checklist Rule Violated | Fix Applied in `com.hcl.ai.members` |
| :-: | :--- | :--- | :--- |
| 1 | `MemberEntity` returned from controller (leaking `internalNotes`) | Never expose JPA entities as API responses | Created `CreateMemberRequest`, `UpdateMemberRequest`, `MemberResponse` DTO records |
| 2 | `@PostMapping("/createMember")`, `@GetMapping("/getAllMembers")` | No verbs in REST URIs (use plural nouns + HTTP methods) | Normalized to `GET/POST /api/v1/members`, `GET/PUT/DELETE /api/v1/members/{id}` |
| 3 | `POST` returned `200 OK`; `DELETE` returned `200 OK` | Use `201 Created` + `Location` on create; `204 No Content` on delete | Updated `MemberController` to return `ResponseEntity.created(location)` & `noContent()` |
| 4 | Missing `@Valid`, `@Email`, `@Pattern`, `@Positive` | Always validate DTOs and path/query params | Added `@Validated` on controller, `@Valid` on body, `@Pattern("^MEM\\d{3,6}$")`, `@Email` |
| 5 | `@Autowired` field injection on service & controller | Use constructor injection for immutability & testability | Replaced with `private final` fields + constructor injection |
| 6 | Unbounded `List<MemberEntity> findAll()` | Paginate collection endpoints | Added `Pageable` + `searchMembers(..., Pageable)` returning `Page<MemberResponse>` |
| 7 | Missing `@Transactional` & raw `RuntimeException` (`500`) | Wrap mutations in `@Transactional`; return RFC 7807 `ProblemDetail` | Added `@Transactional` / `readOnly = true` and `DuplicateResourceException` (`409`) / `ResourceNotFoundException` (`404`) |

---

## 2. Smart Banking Module 2 (`Loans`) — Summary
All 7 violations audited and fixed in `com.hcl.ai.loans` (logged in detail in [AI-USAGE.md](./AI-USAGE.md)), backed by Flyway migrations (`V1__init_schema.sql`, `V2__seed_data.sql`) and verified via `MemberAndLoanAiReviewTest`.
