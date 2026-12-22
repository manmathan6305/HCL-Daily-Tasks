# JPA Entities, Repositories, Derived Queries & `@Query`

## 1. Entity Mapping Essentials
- **`@Entity` & `@Table(name = "...")`**: Maps a Java class to a relational table (`BookEntity` -> `books`, `AccountEntity` -> `bank_accounts`).
- **`@Id` & `@GeneratedValue`**:
  - `GenerationType.IDENTITY` delegates primary-key auto-increment to MySQL `AUTO_INCREMENT` (used in `BookEntity`).
  - Assigned business keys (`accountNumber`, `transactionId`, `customerId`, `branchCode`) use `@Id` without `@GeneratedValue`.
- **`@Column`**: Enforces exact column name, nullability, uniqueness, length, and `precision`/`scale` for `BigDecimal` monetary columns (`precision = 15, scale = 2`).
- **`@Enumerated(EnumType.STRING)`**: Always prefer `STRING` over `ORDINAL` so inserting or reordering enum constants never corrupts existing rows.
- **No-arg constructor**: JPA requires a `protected` (or `public`) no-arg constructor on every `@Entity`.

---

## 2. `JpaRepository<T, ID>` & Query Methods
Spring Data JPA generates repository implementations at startup:
1. **Derived Query Methods** (parsed from method names):
   - `findByAuthorContainingIgnoreCase(String author)` -> `WHERE LOWER(author) LIKE LOWER('%...%')`
   - `existsByIsbn(String isbn)` -> fast existence check without hydrating full entity
   - `findByCustomerIdIgnoreCaseAndStatusOrderByAccountNumberAsc(...)`
2. **JPQL `@Query`** (queries entity fields, portable across databases):
   ```java
   @Query("SELECT COALESCE(SUM(a.balance), 0) FROM AccountEntity a WHERE UPPER(a.customerId) = UPPER(:customerId) AND a.status = 'ACTIVE'")
   BigDecimal sumActiveBalanceByCustomerId(@Param("customerId") String customerId);
   ```
3. **Native SQL `@Query(nativeQuery = true)`** (queries physical table/columns directly):
   ```java
   @Query(value = "SELECT * FROM books WHERE available_copies > 0 ORDER BY available_copies DESC, id ASC", nativeQuery = true)
   List<BookEntity> findAvailableBooksNative();
   ```
