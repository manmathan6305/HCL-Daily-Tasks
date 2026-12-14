# SQL Checkpoint Revision Quiz (Days 18–23: Normalisation, Joins, Aggregation, Constraints, Transactions)

### Q1: How do you prove a schema is in 3rd Normal Form (3NF)?
**Answer:** First confirm **1NF** (every cell holds an atomic scalar value with no repeating groups and a defined primary key), then **2NF** (no partial dependencies of non-key attributes on part of a composite primary key), and finally **3NF** (no transitive dependencies where a non-key attribute determines another non-key attribute). In `schema.sql`, extracting `branches` from `bank_accounts` eliminates the transitive dependency `branch_code -> (branch_name, city, ifsc_code, region)`.

### Q2: Why does adding `WHERE right_table.col = 'X'` break a `LEFT JOIN`?
**Answer:** In SQL's logical execution pipeline (`FROM -> JOIN -> WHERE -> GROUP BY -> HAVING -> SELECT -> ORDER BY`), `WHERE` executes **after** the `LEFT JOIN` pads unmatched left rows with `NULL`s for every right-table column. Checking `right_table.col = 'X'` against `NULL` evaluates to `UNKNOWN`, silently discarding every unmatched left row and degrading the query into an `INNER JOIN`. Place right-table filter predicates inside the `LEFT JOIN ... ON` clause instead.

### Q3: How do you prevent 1:N join fan-out when aggregating balances and transactions?
**Answer:** Joining `bank_accounts` (parent) directly to `account_transactions` (child) duplicates each account's `balance` once per transaction row. Fix this by pre-aggregating `account_transactions` inside a CTE (`WITH txn_rollup AS (... GROUP BY account_number)`) before joining to `bank_accounts`.

### Q4: What is the difference between `WHERE` and `HAVING`?
**Answer:** `WHERE` filters individual rows **before** `GROUP BY` (allowing indexes to prune rows early and preventing invalid rows from entering aggregate sums). `HAVING` filters whole groups **after** `GROUP BY` using aggregate expressions (e.g., `HAVING SUM(amount) > 35000.00`). Placing non-grouped row attributes in `HAVING` fails strict `ONLY_FULL_GROUP_BY` checks.

### Q5: Compare `ON DELETE RESTRICT` vs `ON DELETE CASCADE` in banking schemas.
**Answer:** `ON DELETE RESTRICT` on `bank_accounts.customer_id -> bank_customers.customer_id` protects financial integrity by blocking customer deletion while accounts still exist. `ON DELETE CASCADE` automatically removes dependent child rows when a parent record is purged (used cautiously on staging/detail records or constrained to administrative cleanup).

### Q6: What does `EXPLAIN` / `EXPLAIN QUERY PLAN` tell you when evaluating a composite index?
**Answer:** It reveals whether the optimizer performs a full `SCAN` (reading every row, $O(N)$) or an `INDEX SEARCH` (`SEARCH ... USING INDEX idx_txn_account_time`, $O(\log N)$ B-Tree traversal). Leftmost-prefix ordering matters: `idx_txn_account_time(account_number, txn_timestamp DESC)` accelerates queries filtering by `account_number` alone or `(account_number, txn_timestamp)`.

### Q7: How does `ROLLBACK` preserve ACID invariants, and how do you stop Lost Updates?
**Answer:** When any statement inside an explicit transaction fails (e.g., a `CHECK (balance >= 0.00)` violation), `ROLLBACK` atomically undoes every preceding partial write so total ledger funds remain invariant. Under concurrent updates (`Session A` and `Session B` reading the same balance simultaneously), pessimistic row locking (`SELECT ... FOR UPDATE`) serializes conflicting writers so neither overwrites the other's committed delta.

### Q8: Why does `COUNT(*)` differ from `COUNT(reference_code)`?
**Answer:** `COUNT(*)` counts every row in the group including rows with `NULL` columns, whereas `COUNT(column_name)` ignores `NULL` values. Auditing `COUNT(*) - COUNT(reference_code)` immediately quantifies rows missing external clearing references.
