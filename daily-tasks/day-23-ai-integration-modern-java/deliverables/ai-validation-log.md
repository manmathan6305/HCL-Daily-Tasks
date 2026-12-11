# Day 23 Deliverable: AI Validation Log (3 Stream Pipelines + 3 SQL Reports + Project Audit)

**Done-When Target:** *Every AI output verified against known results*  
**Verification Runners:** `src/AiValidationRunner.java` (Java 21 Streams) & `test_runner.py` (SQLite SQL)

---

## 1. Hands-On Drill: 3 AI Stream Pipelines (Deterministic 8-Order Dataset)

### Dataset Known Totals
- **Orders:** `ORD-1`..`ORD-8` across `Electronics`, `Office`, `Audio`, `Books`, with `DELIVERED`, `PENDING` (`ORD-3` Electronics `$100.00`), and `CANCELLED` (`ORD-8` Electronics `$120.00`).
- **Expected Delivered Revenue by Category:** `Electronics=$950.00`, `Office=$600.00`, `Audio=$250.00`, `Books=$45.00`.
- **Expected Delivered Spend by Customer:** `C-01=$550.00`, `C-02=$250.00`, `C-03=$1045.00`.
- **Expected Distinct Delivered Products (`>= $100.00`):** `"4K Monitor, Ergonomic Chair, Studio Headphones, USB-C Dock"`.

| Pipeline | AI Bug Category | Buggy AI Behavior Observed | Corrected Pipeline Fix | Known Answer Verification |
| :--- | :--- | :--- | :--- | :--- |
| **Stream 1: Revenue by Category** | Side-effect mutation (`parallelStream().forEach` into unsynchronized `HashMap`) + wrong filter (`!= CANCELLED`) | Non-deterministic failure: threw `ConcurrentModificationException` in `HashMap.merge` on run 1, and lost `$400` in race (`$650.00` observed vs `$950.00` expected) while leaking `PENDING` `$100` on run 2 | Pure `Collectors.groupingBy(OrderRecord::category, Collectors.summingDouble(OrderRecord::lineTotal))` after `OrderRecord::isDelivered`, wrapped in `Map.copyOf` | **PASS** — Sequential & parallel both match `{Electronics=950.0, Office=600.0, Audio=250.0, Books=45.0}`; unmodifiable asserted |
| **Stream 2: Customer Spend Map** | Wrong collector (`Collectors.toMap` missing merge function; mutable map) | Crashed with `IllegalStateException: Duplicate key C-01 (attempted merging values 400.0 and 150.0)` | `Collectors.toUnmodifiableMap(OrderRecord::customerId, OrderRecord::lineTotal, Double::sum)` | **PASS** — `{C-01=550.0, C-02=250.0, C-03=1045.0}`; `UnsupportedOperationException` on mutation verified |
| **Stream 3: High-Value Product List** | Readability (nested block lambda) + `peek()` mutating external `StringBuilder` + `.distinct()` before `.map()` | Emitted unsorted, duplicate string with trailing comma: `"4K Monitor, USB-C Dock, Studio Headphones, Ergonomic Chair, 4K Monitor, "` | Method-reference pipeline: `.filter(OrderRecord::isDelivered)` -> `.filter(...)` -> `.map(OrderRecord::productName)` -> `.distinct()` -> `.sorted()` -> `.collect(Collectors.joining(", "))` | **PASS** — Exact match `"4K Monitor, Ergonomic Chair, Studio Headphones, USB-C Dock"` |

---

## 2. Hands-On Drill: 3 AI SQL Reports (Deterministic 6-Customer Dataset)

| Report | AI SQL Error | Expected Row Count & Values | Buggy AI Output Observed | Corrected SQL Fix | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **SQL 1: Customer Completed Orders** | **Wrong join type** (`LEFT JOIN` negated by `WHERE o.status = 'COMPLETED'`) | **6 rows** (`C-01`..`C-06`, preserving `C-04`, `C-05`, `C-06` at `0 / 0.00`) | **3 rows** (dropped `C-04` 0-order, `C-05` `CANCELLED`-only, `C-06` `PENDING`-only) | Moved predicate into join condition: `LEFT JOIN drill_orders o ON c.customer_id = o.customer_id AND o.status = 'COMPLETED'` + `COUNT(o.order_id)` | **PASS (6/6)** |
| **SQL 2: Category Revenue (`COMPLETED`)** | **Missing `GROUP BY` columns** (`cat.category_name, p.product_name`) + **Join Fan-Out** (`SUM(o.total_amount)`) | **3 rows** (`Electronics: 3 units / $650.00`, `Office: 2 / $600.00`, `Audio: 1 / $250.00`) | Inflated `Electronics` to **`$1,200.00`** (`ORD-101` `$550` double-counted across 2 items) and violated `ONLY_FULL_GROUP_BY` | Added `cat.category_name` to `GROUP BY`, removed un-grouped `p.product_name`, summed line-item `oi.quantity * oi.unit_price` | **PASS (3/3)** |
| **SQL 3: Cities Revenue `> $500`** | **`HAVING` vs `WHERE`** (`HAVING o.status = 'COMPLETED' AND SUM(...) > 500`) | **2 rows** (`Mumbai: 2 / $800.00`, `Bangalore: 2 / $700.00`) | Leaked `PENDING` `ORD-102` (`$100`) into Mumbai -> **`$900.00` across 3 orders** (fails strict `ONLY_FULL_GROUP_BY`) | Moved `WHERE o.status = 'COMPLETED'` before `GROUP BY c.city`; kept `HAVING SUM(o.total_amount) > 500.00` | **PASS (2/2)** |

---

## 3. Smart Banking Project Verification Matrix (`AI-USAGE.md` Audit Summary)

| Item | Defect Fixed | Buggy Output Observed | Verified Corrected Output |
| :--- | :--- | :--- | :--- |
| **Project Stream 1** | Side-effect `EnumMap.forEach` + missing `ACTIVE` filter + `double` | `SAVINGS = 85000.00` (included `FROZEN` `ACC-B501`) | `SAVINGS=70000.00`, `CURRENT=60000.00`, `SALARY=55000.00` (`BigDecimal`, unmodifiable) |
| **Project Stream 2** | `Collectors.toMap` missing multi-account merge logic | `IllegalStateException: Duplicate key CUST-B01` | `{CUST-B01=[ACC-B101, ACC-B102], CUST-B02=[ACC-B201], CUST-B04=[ACC-B401]}` |
| **Project Stream 3** | Unreadable block lambda emitting `null` + side-effect list | 7-element list containing 4 `null` entries, unsorted | 3 clean sorted `DEBIT >= $15,000` compliance alerts |
| **Project SQL 1** | `INNER JOIN` + `WHERE a.status='ACTIVE'` dropped `0`-account customer | `3` rows (`CUST-B03` missing) | `4/4` rows on edge seed (`CUST-B03` = `0 / 0.00`); `20/20` rows on Day 19 seed |
| **Project SQL 2** | 1:N join fan-out inflated `SUM(a.balance)` + missing `GROUP BY` cols | `CUST-B01` inflated to `$140,000.00` (expected `$100,000.00`) | `3/3` rows on edge seed (`CUST-B01=$100k/$37k`, `CUST-B04=$55k/$35k`, `CUST-B02=$30k/$12k`); `20/20` rows on Day 19 seed |
| **Project SQL 3** | `HAVING t.txn_type = 'DEBIT'` instead of `WHERE` | Evaluated arbitrary `CREDIT` row -> `0` rows (expected `2`) | `2/2` rows (`Mumbai=$37,000.00`, `Bangalore=$35,000.00`); Day 19 seed `1/1` (`Delhi=$50,000.00`) |
