# JPA Entity Relationships, N+1 Prevention & Pagination (`Pageable` / `Sort`)

## 1. Entity Relationships & Owning Side
- **`@ManyToOne` / `@OneToMany` (Bi-directional)**:
  - The `@ManyToOne` side holds the foreign key (`@JoinColumn(name = "author_id")`) and is ALWAYS the **owning side** (`BookEntity.author`, `AccountEntity.customer`, `AccountEntity.branch`, `TransactionEntity.account`).
  - The `@OneToMany(mappedBy = "...")` side is the **inverse side** (`AuthorEntity.books`, `CustomerEntity.accounts`, `AccountEntity.transactions`). Use helper methods (`author.addBook(book)`) to keep both sides in sync.
- **`@ManyToMany`**:
  - `BookEntity.categories` owns the join table `@JoinTable(name = "book_categories", joinColumns = ..., inverseJoinColumns = ...)`; `CategoryEntity.books` uses `mappedBy = "categories"`.
- **Fetch Types**:
  - Default `LAZY` on all `@OneToMany` / `@ManyToMany`, and explicitly set `fetch = FetchType.LAZY` on `@ManyToOne` as well (since JPA defaults `@ManyToOne` to `EAGER`).

---

## 2. Fixing the N+1 Query Problem
With `LAZY` associations, loading $N$ parent rows (`SELECT * FROM books`) and then reading `book.getAuthor().getName()` in a loop fires $1 + N$ SQL queries.

**Fix 1 — `JOIN FETCH` for full lists**:
```java
@Query("SELECT DISTINCT b FROM BookEntity b JOIN FETCH b.author LEFT JOIN FETCH b.categories ORDER BY b.id ASC")
List<BookEntity> findAllWithAuthorAndCategories();
```
Executes **1 single SQL query** instead of $1 + N$.

**Fix 2 — Paginated `JOIN FETCH` with explicit `countQuery` (only `@ManyToOne` / `@OneToOne`)**:
```java
@Query(
    value = "SELECT b FROM BookEntity b JOIN FETCH b.author",
    countQuery = "SELECT COUNT(b) FROM BookEntity b"
)
Page<BookEntity> findAllPagedWithAuthor(Pageable pageable);
```
Fetching `@ManyToOne` (`author`, `customer`, `branch`) via `JOIN FETCH` preserves true SQL `LIMIT`/`OFFSET` and `ORDER BY` via `Pageable` & `Sort` without triggering Hibernate's in-memory collection-fetch warning (`HHH90003004`).
