# Validating AI-Generated SQL: Joins, Aggregations & Row Counts

## 1. The Golden Rule: Validate Against Expected Row Counts First
AI-generated SQL looks syntactically clean and executes without throwing errors on permissive engines—yet produces silently wrong business metrics. Always verify AI SQL against a small, hand-calculated test dataset by checking:
1. **Expected Row Count:** Does a customer summary return *all* customers (including zero-activity rows) or silently drop them?
2. **Aggregate Conservation (`SUM` / `COUNT`):** Does `SUM(balance)` match the true table sum, or did a 1:N join multiply balances?
3. **Null & Boundary Cases:** Are `NULL` values, `CANCELLED`/`DORMANT` statuses, and empty groups handled according to specification?

---

## 2. Common AI SQL Errors & How to Catch Them

### Error 1: Wrong Join Type (and `LEFT JOIN` Sabotaged by `WHERE`)
- **Dropping zero-match rows with `INNER JOIN`:**
  When a requirement states *"List every customer with their total completed orders (0 if none)"*, AI often emits `INNER JOIN orders`. Any customer with 0 orders disappears from the result set.
- **Turning `LEFT JOIN` back into `INNER JOIN` via `WHERE`:**
  Even when prompted for `LEFT JOIN`, AI frequently writes:
  ```sql
  FROM customers c
  LEFT JOIN orders o ON c.customer_id = o.customer_id
  WHERE o.status = 'COMPLETED'
  ```
  Because unmatched rows produce `o.status IS NULL`, `NULL = 'COMPLETED'` evaluates to `UNKNOWN`, filtering out every customer with zero orders *and* every customer whose only orders are `CANCELLED`.
- **Fix:** Move the right-table predicate into the `ON` clause (`LEFT JOIN orders o ON c.customer_id = o.customer_id AND o.status = 'COMPLETED'`), and use `COUNT(o.order_id)` (never `COUNT(*)`, which counts the `NULL`-padded row as `1`!).

### Error 2: Join Fan-Out (Cartesian Multiplication) & Missing `GROUP BY` Columns
- **Missing `GROUP BY` columns:**
  AI frequently selects non-aggregated columns (`cat.category_name`, `p.product_name`, `c.full_name`) while grouping only by `cat.category_id` or `c.customer_id`.
  - In **MySQL 8+ (`ONLY_FULL_GROUP_BY`)** and **PostgreSQL**, this triggers a hard SQL error unless functionally dependent on a primary key (and fails completely for unrelated columns like `p.product_name`).
  - In **SQLite** or permissive MySQL modes, it silently picks an arbitrary row value—masking the bug!
- **Join Fan-Out Overcounting:**
  Joining a parent (`bank_accounts`) to a 1:N child (`account_transactions`) and computing `SUM(a.balance)` causes each account balance to be added once *per transaction*! Similarly, joining `orders` to `order_items` and summing `o.total_amount` inflates order revenue by the line-item count.
- **Fix:** Pre-aggregate the 1:N child table inside a CTE (`WITH txn_summary AS (...)`) before joining to the parent, or sum strictly at the finest grain (`oi.quantity * oi.unit_price`), and include all non-aggregated `SELECT` columns in `GROUP BY`.

### Error 3: `HAVING` vs `WHERE` Misuse
SQL logical execution order is:
$$\text{FROM} \rightarrow \text{JOIN} \rightarrow \text{WHERE} \rightarrow \text{GROUP BY} \rightarrow \text{HAVING} \rightarrow \text{SELECT} \rightarrow \text{ORDER BY}$$

| Mistake | Example | Why It Is Wrong | Fix |
| :--- | :--- | :--- | :--- |
| **Row filter placed in `HAVING`** | `GROUP BY city HAVING o.status = 'COMPLETED' AND SUM(amt) > 500` | `o.status` is not grouped or aggregated. Fails in strict SQL; in SQLite evaluates an arbitrary row's status *after* summing `CANCELLED` rows into `SUM(amt)`! | Filter row status in `WHERE o.status = 'COMPLETED'` **before** `GROUP BY`. |
| **Aggregate placed in `WHERE`** | `WHERE SUM(amt) > 500 GROUP BY city` | Aggregates do not exist during the `WHERE` phase (syntax error in all SQL dialects). | Move aggregate threshold `HAVING SUM(amt) > 500` **after** `GROUP BY`. |

---

## 3. SQL Verification Protocol
1. Seed a tiny **deterministic dataset** containing at least: 1 entity with 0 children, 1 entity with multiple children, 1 entity with only excluded-status children (`CANCELLED` / `DORMANT`), and 1 multi-item parent row.
2. Calculate the exact expected row count and numeric totals manually.
3. Run the AI SQL against SQLite / MySQL and assert both `len(rows) == expected_count` and exact row contents.
4. Inspect `GROUP BY` completeness and check `WHERE` vs `HAVING` placement for strict `ONLY_FULL_GROUP_BY` compliance.
