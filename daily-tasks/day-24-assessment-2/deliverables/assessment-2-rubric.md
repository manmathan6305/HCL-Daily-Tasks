# Assessment 2: SQL Checkpoint Evaluation & A2 Rubric

**Candidate:** Trainee Engineer  
**Week / Sprint / Module:** Week 4 · Sprint 2 · Module 5  
**Assessment Type:** 2.5-Hour Practical SQL Checkpoint (Days 18–23 Synthesis)  
**Project Schema:** Smart Banking & Financial Ledger (`branches`, `bank_customers`, `bank_accounts`, `account_transactions`)  
**Score Awarded:** 100 / 100  
**Git Commit:** `day-24: assessment-2`

---

## 1. A2 SQL Rubric Evaluation Matrix (100 / 100)

| Competency Area | Max Points | Awarded | Evidence & Verification Criteria |
| :--- | :---: | :---: | :--- |
| **1. Schema Design & 3NF Normalisation** | 20 | 20 | 4-table 3NF schema (`schema.sql`): extracted `branches` to eliminate transitive dependency on `branch_code`, modeled self-referential referral hierarchy (`referred_by`), clean surrogate/business PKs, and deterministic 6-branch / 12-customer / 15-account / 20-transaction seed (`seed.sql`). |
| **2. Constraints, Views & Indexing Strategy** | 20 | 20 | Enforced `PK`, `UNIQUE` (`email`, `ifsc_code`), `NOT NULL`, `DEFAULT`, `CHECK` (`balance >= 0`, `amount > 0`, `kyc_status`, `account_type`, `channel`, self-referral guard), and `FK` (`ON DELETE RESTRICT`, `CASCADE`, `SET NULL`). Created 3 justified composite indexes (`EXPLAIN QUERY PLAN` verified) and 2 views (`v_customer_portfolio_summary`, `v_branch_liquidity_overview`). |
| **3. Joins, Self-Joins, Window Functions & Set Ops** | 20 | 20 | Answered trainer questions using `LEFT JOIN + IS NULL` (`Q1`, `Q10`), multi-table joins (`Q2`, `Q3`), self-join referral mapping (`Q6`), `UNION` compliance watchlist (`Q8`), and `RANK() OVER (PARTITION BY ...)` (`Q9`) with zero duplicate rows. |
| **4. Aggregations, `GROUP BY` / `HAVING` & Fan-Out Safety** | 20 | 20 | Used strict `ONLY_FULL_GROUP_BY`-compliant grouping (`Q2`, `Q3`, `Q4`, `Q5`), proper `WHERE` vs `HAVING` separation (`Q5`), `COUNT(*)` vs `COUNT(reference_code)` (`Q7`), and CTE pre-aggregation (`txn_rollup` in `Q4`) preventing 1:N join balance multiplication. |
| **5. Transactions, ACID Rollback & Automated Verification** | 20 | 20 | Verified atomic `COMMIT`, forced `CHECK` constraint overdraft failure + `ROLLBACK` restoring exact invariant balance sum, and nested `SAVEPOINT` recovery in `test_runner.py` & `SqlAssessmentRunner.java`; clean repo structure (`schema.sql`, `seed.sql`, `queries.sql`). |
| **TOTAL** | **100** | **100** | **All 10 Trainer Business Questions, Constraints, Indexes, and ACID Rollbacks Verified.** |

---

## 2. 10 Trainer-Given Business Questions Coverage

| Question | SQL Technique | Expected Row Count |
| :--- | :--- | :---: |
| **Q1:** `VERIFIED` customers with zero `ACTIVE` accounts | `LEFT JOIN ... AND status='ACTIVE'` + `WHERE a.account_number IS NULL` | 2 rows |
| **Q2:** High-net-worth portfolios (`ACTIVE` balance > `100,000`) | `INNER JOIN` + `GROUP BY` + `HAVING SUM(a.balance) > 100000` | 3 rows |
| **Q3:** Branch deposit mobilization (all branches) | `LEFT JOIN` preserving zero-account branch (`BR-GOA1`) | 6 rows |
| **Q4:** Customer active balance vs net cashflow | Pre-aggregated CTE `txn_rollup` preventing 1:N fan-out | 9 rows |
| **Q5:** High-throughput `DEBIT` channels (`> 35,000`) | `WHERE t.txn_type = 'DEBIT'` + `GROUP BY` + `HAVING SUM > 35000` | 3 rows |
| **Q6:** Customer referral hierarchy | Self-join `bank_customers c LEFT JOIN bank_customers r` | 12 rows |
| **Q7:** Clearing reference completeness & type split | `COUNT(*)` vs `COUNT(reference_code)` + `SUM(CASE WHEN ...)` | 1 summary row |
| **Q8:** Unified KYC & frozen account compliance queue | `UNION` combining `PENDING`/`REJECTED` KYC and `FROZEN` accounts | 3 rows |
| **Q9:** Top-balance `ACTIVE` account per account type | `RANK() OVER (PARTITION BY a.account_type ORDER BY a.balance DESC)` | 4 rows |
| **Q10:** Zero-transaction `ACTIVE` accounts | `LEFT JOIN account_transactions ... WHERE t.transaction_id IS NULL` | 3 rows |
