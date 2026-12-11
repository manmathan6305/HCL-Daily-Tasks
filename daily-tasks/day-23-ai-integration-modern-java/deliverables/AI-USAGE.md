# AI-USAGE.md — Smart Banking & Financial Ledger (Day 23: Modern Java Streams + SQL)

**Project:** Smart Banking & Financial Ledger (`bank_customers`, `bank_accounts`, `account_transactions`)  
**Module / Sprint:** Week 4 · Sprint 2 · Module 5  
**Topic:** AI Integration (Modern Java + SQL)  
**Git Commit:** `day-23: ai-integration-modern-java`  
**Verification Suites:** `src/AiValidationRunner.java` (Java 21) and `test_runner.py` (SQLite)

---

## 1. Project AI Stream Corrections (`>= 2` Required — 3 Logged)

### Project Stream Correction 1 — Active Portfolio Balance by Account Type
- **Written Requirement:** Compute an immutable `Map<BankAccount.Type, BigDecimal>` summing balances for `ACTIVE` accounts grouped by `AccountType` (`SAVINGS`, `CURRENT`, `SALARY`) using exact decimal arithmetic.
- **Defect Category:** **Side Effects + Missing Filter + Floating-Point Drift**
- **AI-Generated Code (Before):**
  ```java
  Map<BankAccount.Type, Double> totals = new EnumMap<>(BankAccount.Type.class);
  accounts.stream()
          .forEach(acc -> totals.merge(
                  acc.accountType(),
                  acc.balance().doubleValue(),
                  Double::sum
          ));
  return totals;
  ```
- **What Failed Under Verification:**
  1. Mutated an external `EnumMap` inside `.forEach(...)` instead of using a pure `Collector`.
  2. Omitted the `BankAccount::isActive` filter, leaking `DORMANT` (`ACC-B202`, $20,000) and `FROZEN` (`ACC-B501`, $15,000) balances into active totals (`SAVINGS` returned `85,000.00` instead of `70,000.00`; `CURRENT` returned `80,000.00` instead of `60,000.00`).
  3. Converted `BigDecimal` to `double`, risking IEEE-754 rounding drift in financial totals.
- **Corrected Version (After):**
  ```java
  Map<BankAccount.Type, BigDecimal> grouped = accounts.stream()
          .filter(BankAccount::isActive)
          .collect(Collectors.groupingBy(
                  BankAccount::accountType,
                  Collectors.reducing(BigDecimal.ZERO, BankAccount::balance, BigDecimal::add)
          ));
  return Map.copyOf(grouped);
  ```
- **Verified Result:** `SAVINGS=70000.00`, `CURRENT=60000.00`, `SALARY=55000.00` (exact match, unmodifiable map verified).

---

### Project Stream Correction 2 — Active Account Numbers Grouped by Customer
- **Written Requirement:** Build an unmodifiable index mapping each customer ID with active accounts to their sorted list of active account numbers.
- **Defect Category:** **Wrong Collector (`Collectors.toMap` Duplicate Key Crash)**
- **AI-Generated Code (Before):**
  ```java
  return accounts.stream()
          .filter(BankAccount::isActive)
          .collect(Collectors.toMap(
                  BankAccount::customerId,
                  BankAccount::accountNumber
          ));
  ```
- **What Failed Under Verification:**
  - `CUST-B01` owns two active accounts (`ACC-B101` and `ACC-B102`). Calling `Collectors.toMap` with a single-value mapper and no merge/grouping strategy threw `IllegalStateException: Duplicate key CUST-B01 (attempted merging values ACC-B101 and ACC-B102)` on the deterministic test dataset.
- **Corrected Version (After):**
  ```java
  Map<String, List<String>> grouped = accounts.stream()
          .filter(BankAccount::isActive)
          .collect(Collectors.groupingBy(
                  BankAccount::customerId,
                  Collectors.mapping(
                          BankAccount::accountNumber,
                          Collectors.collectingAndThen(
                                  Collectors.toList(),
                                  list -> list.stream().sorted().toList()
                          )
                  )
          ));
  return Map.copyOf(grouped);
  ```
- **Verified Result:** `{CUST-B01=[ACC-B101, ACC-B102], CUST-B02=[ACC-B201], CUST-B04=[ACC-B401]}` (`DORMANT` account `ACC-B202` excluded; outer map and inner lists verified unmodifiable).

---

### Project Stream Correction 3 — High-Value Debit Compliance Alerts
- **Written Requirement:** Return an unmodifiable list of formatted alert strings for `DEBIT` transactions `>= $15,000.00`, ordered from highest amount to lowest.
- **Defect Category:** **Readability + Side-Effect List Mutation + `null` Elements**
- **AI-Generated Code (Before):**
  ```java
  List<String> sideEffectLog = new ArrayList<>();
  return transactions.stream()
          .map(txn -> {
              if (txn.txnType() == BankTransaction.TxnType.DEBIT) {
                  if (txn.amount().compareTo(threshold) >= 0) {
                      String msg = txn.formatComplianceAlert();
                      sideEffectLog.add(msg);
                      return msg;
                  } else {
                      return null;
                  }
              } else {
                  return null;
              }
          })
          .toList();
  ```
- **What Failed Under Verification:**
  - Nested 12-line block lambda returned `null` for `CREDIT` and low-value transactions (producing a 7-element list with 4 `null` entries instead of 3 clean alerts), mutated an unused `sideEffectLog`, and omitted descending sorting.
- **Corrected Version (After):**
  ```java
  return transactions.stream()
          .filter(BankTransaction::isDebit)
          .filter(txn -> txn.amount().compareTo(threshold) >= 0)
          .sorted(Comparator.comparing(BankTransaction::amount).reversed()
                  .thenComparing(BankTransaction::transactionId))
          .map(BankTransaction::formatComplianceAlert)
          .toList();
  ```
- **Verified Result:** Clean 3-element unmodifiable list: `TXN-B07 ($35000.00)`, `TXN-B03 ($22000.00)`, `TXN-B02 ($15000.00)`.

---

## 2. Project AI SQL Corrections (`>= 2` Required — 3 Logged)

### Project SQL Correction 1 — Verified Customer Active Portfolio Summary
- **Written Requirement:** Return all `VERIFIED` customers (`4` rows in edge dataset), showing active account count and total active balance (`0 / 0.00` if they have no active accounts).
- **Defect Category:** **Wrong Join Type (`INNER JOIN` + `WHERE` Filter Placement)**
- **AI-Generated SQL (Before):**
  ```sql
  SELECT c.customer_id, c.full_name, c.city, COUNT(a.account_number), SUM(a.balance)
  FROM bank_customers c
  INNER JOIN bank_accounts a ON c.customer_id = a.customer_id
  WHERE c.kyc_status = 'VERIFIED' AND a.status = 'ACTIVE'
  GROUP BY c.customer_id, c.full_name, c.city;
  ```
- **What Failed Under Verification:**
  - Expected `4` rows; returned `3` rows. Newly KYC-verified customer `CUST-B03` (who has 0 accounts) was silently dropped by `INNER JOIN`. Placing `a.status = 'ACTIVE'` in `WHERE` would likewise defeat a `LEFT JOIN`.
- **Corrected SQL (After):**
  ```sql
  SELECT c.customer_id,
         c.full_name,
         c.city,
         COUNT(a.account_number) AS active_accounts,
         COALESCE(SUM(a.balance), 0.00) AS total_active_balance
  FROM bank_customers c
  LEFT JOIN bank_accounts a
         ON c.customer_id = a.customer_id
        AND a.status = 'ACTIVE'
  WHERE c.kyc_status = 'VERIFIED'
  GROUP BY c.customer_id, c.full_name, c.city
  ORDER BY c.customer_id ASC;
  ```
- **Verified Result:** `4/4` rows on edge dataset (`CUST-B03` shows `0` active / `0.00`) and `20/20` rows on Day 19 project seed.

---

### Project SQL Correction 2 — Customer Active Balance vs Debit Volume Audit
- **Written Requirement:** For each customer with `ACTIVE` accounts, compute their true `active_balance` and `total_debit_volume`, returning `customer_id`, `full_name`, and `city`.
- **Defect Category:** **Missing `GROUP BY` Columns + 1:N Join Fan-Out Multiplication**
- **AI-Generated SQL (Before):**
  ```sql
  SELECT c.customer_id, c.full_name, c.city,
         SUM(a.balance) AS active_balance,
         SUM(CASE WHEN t.txn_type = 'DEBIT' THEN t.amount ELSE 0 END) AS debit_vol
  FROM bank_customers c
  INNER JOIN bank_accounts a ON c.customer_id = a.customer_id AND a.status = 'ACTIVE'
  LEFT JOIN account_transactions t ON a.account_number = t.account_number
  GROUP BY c.customer_id
  ORDER BY active_balance DESC;
  ```
- **What Failed Under Verification:**
  1. `c.full_name` and `c.city` were omitted from `GROUP BY` (violates `ONLY_FULL_GROUP_BY`).
  2. Joining `bank_accounts` directly to `account_transactions` duplicated each account's `balance` once per transaction row: `CUST-B01` inflated from `$100,000.00` to `$140,000.00` (`ACC-B101` `$40,000` counted twice across 2 transactions), and `CUST-B02` inflated from `$30,000.00` to `$60,000.00`.
- **Corrected SQL (After):**
  ```sql
  WITH account_debits AS (
      SELECT account_number, SUM(amount) AS debit_volume
      FROM account_transactions
      WHERE txn_type = 'DEBIT'
      GROUP BY account_number
  )
  SELECT c.customer_id,
         c.full_name,
         c.city,
         SUM(a.balance) AS active_balance,
         COALESCE(SUM(ad.debit_volume), 0.00) AS total_debit_volume
  FROM bank_customers c
  INNER JOIN bank_accounts a
          ON c.customer_id = a.customer_id
         AND a.status = 'ACTIVE'
  LEFT JOIN account_debits ad
         ON a.account_number = ad.account_number
  GROUP BY c.customer_id, c.full_name, c.city
  ORDER BY active_balance DESC, c.customer_id ASC;
  ```
- **Verified Result:** `3/3` rows with exact balances (`CUST-B01`: `$100,000` balance / `$37,000` debit, `CUST-B04`: `$55,000` / `$35,000`, `CUST-B02`: `$30,000` / `$12,000`).

---

### Project SQL Correction 3 — High-Throughput Debit Cities (`> $30,000.00`)
- **Written Requirement:** Identify cities whose total `DEBIT` transaction volume strictly exceeds `30,000.00`.
- **Defect Category:** **`HAVING` vs `WHERE` Misplacement**
- **AI-Generated SQL (Before):**
  ```sql
  SELECT c.city, COUNT(t.transaction_id) AS txn_cnt, SUM(t.amount) AS vol
  FROM bank_customers c
  INNER JOIN bank_accounts a ON c.customer_id = a.customer_id
  INNER JOIN account_transactions t ON a.account_number = t.account_number
  GROUP BY c.city
  HAVING t.txn_type = 'DEBIT' AND SUM(t.amount) > 30000.00
  ORDER BY vol DESC;
  ```
- **What Failed Under Verification:**
  - `t.txn_type` is an un-grouped row attribute placed in `HAVING` instead of `WHERE`. It violates strict SQL (`ONLY_FULL_GROUP_BY`) and, in SQLite, evaluated `t.txn_type` against an arbitrary `CREDIT` row per city—returning `0` rows instead of `2` cities (or, depending on scan order, mixing `CREDIT` amounts into `SUM(t.amount)`).
- **Corrected SQL (After):**
  ```sql
  SELECT c.city,
         COUNT(t.transaction_id) AS debit_txn_count,
         SUM(t.amount) AS total_debit_volume
  FROM bank_customers c
  INNER JOIN bank_accounts a ON c.customer_id = a.customer_id
  INNER JOIN account_transactions t ON a.account_number = t.account_number
  WHERE t.txn_type = 'DEBIT'
  GROUP BY c.city
  HAVING SUM(t.amount) > 30000.00
  ORDER BY total_debit_volume DESC, c.city ASC;
  ```
- **Verified Result:** `2/2` rows (`Mumbai`: 2 txns / `$37,000.00`; `Bangalore`: 1 txn / `$35,000.00`; `Delhi` `$12,000.00` debit properly excluded).

---

## 3. Cross-Reference: Hands-On Drill Validation Summary
In addition to the 3 Stream + 3 SQL project logs above, the 3 E-Commerce Stream Pipelines and 3 E-Commerce SQL Reports required by the Day 23 Hands-On Task are logged in full detail in [ai-validation-log.md](./ai-validation-log.md) and verified by `AiValidationRunner.java` and `test_runner.py`.
