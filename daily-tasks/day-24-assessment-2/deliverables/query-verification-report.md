# Day 24 Deliverable: SQL Checkpoint Verification Report

## 1. Schema, Seed & Normalisation Baseline
- **Tables Loaded:** `branches` (6), `bank_customers` (12), `bank_accounts` (15), `account_transactions` (20)
- **Ledger Balance Total:** `$1,194,000.00` (`$1,120,000.00` active + `$74,000.00` frozen/dormant/closed)
- **Views Verified:** `v_customer_portfolio_summary` (10 `VERIFIED` customers), `v_branch_liquidity_overview` (6 branches)

---

## 2. Constraints & `EXPLAIN QUERY PLAN` Verification
- **Negative Constraint Tests (7/7 Rejected):** `chk_acc_balance`, `chk_txn_amount`, `chk_cust_kyc`, `chk_cust_email`, `chk_cust_no_self_ref`, `UNIQUE(email)`, and `ON DELETE RESTRICT` (`fk_acc_cust`).
- **`ON DELETE CASCADE` Verified:** Deleting temporary account `ACC-TMP` removed dependent `TXN-TMP` rows atomically (`0` orphaned rows).
- **Index Usage (`EXPLAIN QUERY PLAN`):**
  - `SEARCH account_transactions USING INDEX idx_txn_account_time (account_number=?)`
  - `SEARCH bank_customers USING INDEX idx_cust_city_kyc (city=? AND kyc_status=?)`

---

## 3. Observed Outputs — 10 Trainer-Given Business Queries (`queries.sql`)

| Query | Observed Rows | Key Verified Result | Status |
| :--- | :---: | :--- | :---: |
| **Q1** | 2 rows | `CUST-008` (DORMANT only), `CUST-009` (0 accounts) | **PASS** |
| **Q2** | 3 rows | `CUST-004` (`$360,000`), `CUST-001` (`$230,000`), `CUST-006` (`$174,000`) | **PASS** |
| **Q3** | 6 rows | All branches preserved including `BR-GOA1` (`0` active, `$0.00`) | **PASS** |
| **Q4** | 9 rows | CTE `txn_rollup`: `CUST-004` net `+$94,000`, `CUST-001` net `+$89,500` (zero fan-out) | **PASS** |
| **Q5** | 3 rows | `IMPS` (`$54,000`), `NEFT` (`$42,000`), `CARD` (`$40,000`); `UPI` & `CASH` excluded | **PASS** |
| **Q6** | 12 rows | 5 `DIRECT / ORGANIC` customers + 7 referred customers | **PASS** |
| **Q7** | 1 row | `total=20`, `with_ref=16`, `missing_ref=4`, `CREDIT=9`, `DEBIT=11` | **PASS** |
| **Q8** | 3 rows | `CUST-007` (`FROZEN_ACCOUNT`), `CUST-010` (`KYC_PENDING`), `CUST-011` (`KYC_REJECTED`) | **PASS** |
| **Q9** | 4 rows | `CURRENT: ACC-1005`, `FD: ACC-1006`, `SALARY: ACC-1004`, `SAVINGS: ACC-1001` | **PASS** |
| **Q10** | 3 rows | `ACC-1006`, `ACC-1009`, `ACC-1013` (`ACTIVE` accounts with 0 transactions) | **PASS** |

---

## 4. ACID Transaction Verification
1. **Atomic `COMMIT`:** Transferred `$15,000.00` from `ACC-1001` (`$85,000 -> $70,000`) to `ACC-1003` (`$62,000 -> $77,000`) with paired ledger rows; ledger invariant `$1,194,000.00` preserved.
2. **Forced Failure `ROLLBACK`:** Credited `ACC-1003` by `$5,000.00` followed by invalid `$999,999.00` overdraft debit on `ACC-1001`; `chk_acc_balance` aborted transaction and `ROLLBACK` restored `ACC-1003` to `$77,000.00` and total to `$1,194,000.00`.
3. **`SAVEPOINT` Recovery:** Rolled back nested `$500.00` fee savepoint (`sp_fee`) while committing outer `$2,000.00` debit (`ACC-1001 = $68,000.00`).
