# Reading, Validating & Choosing Contract-First vs Code-First

## 1. Code-First vs Contract-First
| Dimension | Code-First (`springdoc-openapi`) | Contract-First (`openapi-generator`) |
| :--- | :--- | :--- |
| **Source of Truth** | Java controllers, DTOs, Bean Validation & Swagger annotations | Hand-written `openapi.yaml` / `openapi.json` |
| **Workflow** | Write Spring Boot code -> generate `/v3/api-docs` at runtime | Author OpenAPI spec -> review -> generate server stubs & client SDKs |
| **Best Fit** | Rapid internal microservices & single-team Spring Boot APIs | Multi-team public APIs, mobile/frontend parallel development, strict governance |
| **Risk** | Spec can drift accidentally on code refactors if not checked in CI | Initial setup overhead; requires keeping generated stubs clean |

---

## 2. How to Read an OpenAPI Spec Quickly
1. Check **`servers`** to confirm base URLs.
2. Scan **`tags`** and **`paths`** to list every resource URI and HTTP method.
3. Inspect **`requestBody.content['application/json'].schema.$ref`** and follow `$ref` into **`components.schemas`** (Bean Validation annotations like `@NotBlank`, `@Pattern`, `@Size`, `@DecimalMin` appear directly as `minLength`, `maxLength`, `pattern`, `minimum`, and `required`!).
4. Check **`responses`** for each status code (`200`, `201`, `204`, `400`, `404`, `409`, `422`) and inspect `examples` to understand exact error payloads (`ProblemDetail` with `fieldErrors`).

---

## 3. Validating `openapi.json`
After exporting `/v3/api-docs` to `deliverables/openapi.json`, validate the spec before sharing it:
1. **Local CLI / Script Validation (`validate_openapi.py`)**:
   - Checks OpenAPI `3.0.x` structure (`openapi`, `info`, `paths`, `components.schemas`).
   - Resolves every `$ref` (`#/components/schemas/...`) to ensure zero broken references.
   - Verifies every endpoint has `summary`, `responses`, and documented error codes (`400` / `404` / `409` / `422`).
2. **External / CLI Validators**:
   - Swagger Editor (`https://editor.swagger.io`) or `npx @redocly/cli lint deliverables/openapi.json` or `openapi-spec-validator deliverables/openapi.json`.
