# OpenAPI 3.0 & `springdoc-openapi` Reference Guide

## 1. OpenAPI 3.0 Anatomy
An OpenAPI 3.0 document (`openapi.json` or `openapi.yaml`) describes an HTTP API in a machine-readable contract:
- **`openapi`**: Specification version (e.g., `"3.0.1"`).
- **`info`**: Title, version, description, contact, and license.
- **`servers`**: Base URLs (`http://localhost:8080`, staging, production).
- **`tags`**: Logical grouping of endpoints in Swagger UI (`Books`, `Smart Banking - Accounts`, `Smart Banking - Customers`, `Smart Banking - Transfers`).
- **`paths`**: Map of URI templates (`/api/v1/books/{id}`) -> HTTP methods (`get`, `post`, `put`, `patch`, `delete`) -> operation metadata (`summary`, `parameters`, `requestBody`, `responses`).
- **`components.schemas`**: Reusable JSON Schema definitions generated from Java DTO records and classes (`CreateBookRequest`, `AccountResponse`, `ProblemDetail`).

---

## 2. Integrating `springdoc-openapi` in Spring Boot 3
Add a single starter dependency:
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.6.0</version>
</dependency>
```
Default endpoints exposed automatically:
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **OpenAPI YAML**: `http://localhost:8080/v3/api-docs.yaml`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html` (redirects to `/swagger-ui/index.html`)

---

## 3. Core Annotations Used
| Annotation | Placement | Role |
| :--- | :--- | :--- |
| `@Tag` | Controller class | Groups endpoints under a named section in Swagger UI |
| `@Operation` | Controller method | Sets `summary` and `description` for the endpoint |
| `@Parameter` | `@PathVariable` / `@RequestParam` | Documents parameter purpose, required status, and `example` |
| `@RequestBody` (Swagger) | Request body parameter | Adds `@ExampleObject` JSON payloads in Swagger UI |
| `@ApiResponses` / `@ApiResponse` | Controller method | Documents `200`/`201`/`204` success and `400`/`404`/`409`/`422` `ProblemDetail` errors |
| `@Schema` | DTO record / component | Documents field descriptions, examples, and `requiredMode` |
