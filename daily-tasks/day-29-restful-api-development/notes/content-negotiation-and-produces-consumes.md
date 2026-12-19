# Content Negotiation (`Accept` / `Content-Type`) & `produces` / `consumes`

## 1. How Spring MVC Content Negotiation Works
Content negotiation lets a single REST endpoint serve multiple representations (e.g., JSON and XML) of the same resource based on HTTP headers:
- **`Accept` header** (client -> server): Declares which response media type the client prefers (`application/json`, `application/xml`).
- **`Content-Type` header** (client -> server): Declares the media type of the request body sent in `POST`, `PUT`, or `PATCH`.
- **`produces` & `consumes`** on `@GetMapping` / `@PostMapping` / `@PutMapping` / `@PatchMapping`: Explicitly restrict supported representations at the controller method level.

---

## 2. Enabling XML Alongside JSON in Spring Boot
Adding `com.fasterxml.jackson.dataformat:jackson-dataformat-xml` registers `MappingJackson2XmlHttpMessageConverter` automatically alongside `MappingJackson2HttpMessageConverter`:
- `Accept: application/json` -> `Content-Type: application/json`
- `Accept: application/xml` -> `Content-Type: application/xml` (`<BookResponse>`, `<AccountResponse>`, `<List><item>...</item></List>`)
- Unsupported `Accept` header (e.g., `text/csv`) -> Spring MVC automatically returns `406 Not Acceptable`.
- Unsupported `Content-Type` -> Spring MVC automatically returns `415 Unsupported Media Type`.
