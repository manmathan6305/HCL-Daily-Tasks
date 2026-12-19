# Bean Validation (`jakarta.validation`), Custom Constraints & Validation Groups

## 1. Standard Jakarta Bean Validation Annotations
Spring Boot (`spring-boot-starter-validation`) integrates Hibernate Validator with Spring MVC so invalid request payloads are rejected before reaching business logic:

| Annotation | Target | Purpose |
| :--- | :--- | :--- |
| `@NotBlank` | `String` | Non-null and contains at least one non-whitespace character |
| `@NotNull` | Any reference type | Must not be `null` (use for `Integer`, `BigDecimal`, `Enum`, `LocalDate`) |
| `@Size(min, max)` | `String`, collections | Enforces length / size bounds |
| `@Min` / `@Positive` | Numbers | Enforces numeric lower bounds (`>= min`, `> 0`) |
| `@DecimalMin` / `@Digits` | `BigDecimal` | Enforces monetary bounds and integer/fractional precision |
| `@Pattern(regexp)` | `String` | Enforces domain IDs such as `CUST001`, `BR001`, `ACC10001` |
| `@Email` / `@Future` | `String` / Dates | Validates email syntax and future audit dates |

---

## 2. `@Valid` vs `@Validated`
- **`@Valid`** (`jakarta.validation.Valid`): Triggers validation on `@RequestBody` DTOs and nested object graphs (`MethodArgumentNotValidException` on failure).
- **`@Validated`** (`org.springframework.validation.annotation.Validated`):
  1. Placed on a `@RestController` class to enable validation of `@PathVariable` and `@RequestParam` constraints (`@Positive`, `@Size`, `@Pattern`).
  2. Placed on a method parameter with group classes (`@Validated(OnCreate.class)`) to activate specific validation groups.

---

## 3. Custom Class-Level & Field-Level Constraints
1. **Field-level `@ValidIsbn`** (`ValidIsbnValidator`):
   - Returns `true` when `null` or blank so `@NotBlank` handles missing values without duplicate errors.
   - Strips spaces/hyphens and verifies the **ISBN-10 (mod-11)** or **ISBN-13 (mod-10)** checksum.
2. **Cross-field `@ValidCopyCounts`** (`ValidCopyCountsValidator`):
   - Applied at `ElementType.TYPE` on `CreateBookRequest` and `UpdateBookRequest` via `CopyCountAware`.
   - Rejects payloads where `availableCopies > totalCopies` and pins the violation to property node `availableCopies`.
3. **Banking cross-field `@ValidAccountOpening` & `@DistinctTransferAccounts`**:
   - `@ValidAccountOpening` enforces minimum opening deposits per `AccountType` (`SAVINGS >= 500.00`, `CURRENT >= 5000.00`, `SALARY >= 0.00`, `FD >= 10000.00`) and reports the error on `initialDeposit`.
   - `@DistinctTransferAccounts` rejects self-transfers (`sourceAccountNumber == destinationAccountNumber`) and reports the error on `destinationAccountNumber`.

---

## 4. Validation Groups (`OnCreate` vs `OnUpdate`)
Using marker interfaces (`ValidationGroups.OnCreate` and `ValidationGroups.OnUpdate`), a single DTO (`BookGroupRequest`) enforces:
- `@Null(groups = OnCreate.class)` on `id` during creation.
- `@NotNull(groups = OnUpdate.class)` and `@Positive(groups = OnUpdate.class)` on `id` during update.
