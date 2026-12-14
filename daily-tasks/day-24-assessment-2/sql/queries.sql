-- =============================================================================
-- HCL Day 24: ASSESSMENT 2 — SQL Checkpoint (10 Trainer-Given Business Queries)
-- Schema: Smart Banking & Financial Ledger (3NF)
-- =============================================================================

-- Q1: Onboarding Drop-Off / Dormancy Audit (LEFT JOIN + IS NULL semantics)
-- Business Question: List all VERIFIED customers who hold ZERO ACTIVE accounts.
-- Expected Row Count: 2 (CUST-008 Harini [DORMANT only], CUST-009 Inderjeet [0 accounts])
SELECT c.customer_id,
       c.full_name,
       c.city
FROM bank_customers c
LEFT JOIN bank_accounts a
       ON c.customer_id = a.customer_id
      AND a.status = 'ACTIVE'
WHERE c.kyc_status = 'VERIFIED'
  AND a.account_number IS NULL
ORDER BY c.customer_id ASC;

-- Q2: High-Net-Worth Customer Portfolios (JOIN + GROUP BY + HAVING)
-- Business Question: Identify customers whose combined ACTIVE balance exceeds 100,000.00.
-- Expected Row Count: 3 (CUST-004: 360k, CUST-001: 230k, CUST-006: 174k)
SELECT c.customer_id,
       c.full_name,
       c.city,
       COUNT(a.account_number) AS active_accounts,
       SUM(a.balance) AS total_active_balance
FROM bank_customers c
INNER JOIN bank_accounts a
        ON c.customer_id = a.customer_id
       AND a.status = 'ACTIVE'
GROUP BY c.customer_id, c.full_name, c.city
HAVING SUM(a.balance) > 100000.00
ORDER BY total_active_balance DESC, c.customer_id ASC;

-- Q3: Branch Deposit Mobilization Overview (LEFT JOIN preserving 0-account branch)
-- Business Question: Report active account counts and total active deposits across ALL branches.
-- Expected Row Count: 6 (includes BR-GOA1 with 0 accounts / 0.00)
SELECT b.branch_code,
       b.branch_name,
       b.city,
       b.region,
       COUNT(a.account_number) AS active_accounts,
       COALESCE(SUM(a.balance), 0.00) AS total_active_deposits
FROM branches b
LEFT JOIN bank_accounts a
       ON b.branch_code = a.branch_code
      AND a.status = 'ACTIVE'
GROUP BY b.branch_code, b.branch_name, b.city, b.region
ORDER BY total_active_deposits DESC, b.branch_code ASC;

-- Q4: Fan-Out-Safe Customer Active Balance vs Net Ledger Cashflow (CTE Rollup)
-- Business Question: For every customer with ACTIVE accounts, compute active balance alongside
--                    total credits, total debits, and net cashflow without 1:N join inflation.
-- Expected Row Count: 9 active-account customers
WITH txn_rollup AS (
    SELECT account_number,
           SUM(CASE WHEN txn_type = 'CREDIT' THEN amount ELSE 0.00 END) AS credit_total,
           SUM(CASE WHEN txn_type = 'DEBIT'  THEN amount ELSE 0.00 END) AS debit_total
    FROM account_transactions
    GROUP BY account_number
)
SELECT c.customer_id,
       c.full_name,
       SUM(a.balance) AS active_balance,
       COALESCE(SUM(tr.credit_total), 0.00) AS total_credits,
       COALESCE(SUM(tr.debit_total), 0.00) AS total_debits,
       COALESCE(SUM(tr.credit_total), 0.00) - COALESCE(SUM(tr.debit_total), 0.00) AS net_cashflow
FROM bank_customers c
INNER JOIN bank_accounts a
        ON c.customer_id = a.customer_id
       AND a.status = 'ACTIVE'
LEFT JOIN txn_rollup tr
       ON a.account_number = tr.account_number
GROUP BY c.customer_id, c.full_name
ORDER BY active_balance DESC, c.customer_id ASC;

-- Q5: High-Throughput DEBIT Channels (WHERE vs HAVING Separation)
-- Business Question: List payment channels whose total DEBIT outflow exceeds 35,000.00.
-- Expected Row Count: 3 (IMPS: 54k, NEFT: 42k, CARD: 40k; UPI 34.5k and CASH 6k excluded)
SELECT t.channel,
       COUNT(t.transaction_id) AS debit_txn_count,
       MIN(t.amount) AS min_debit,
       ROUND(AVG(t.amount), 2) AS avg_debit,
       MAX(t.amount) AS max_debit,
       SUM(t.amount) AS total_debit_volume
FROM account_transactions t
WHERE t.txn_type = 'DEBIT'
GROUP BY t.channel
HAVING SUM(t.amount) > 35000.00
ORDER BY total_debit_volume DESC, t.channel ASC;

-- Q6: Customer Referral Network Hierarchy (Self-Join with NULL Handling)
-- Business Question: Show each customer alongside the referrer who introduced them.
-- Expected Row Count: 12 (5 organic customers labeled 'DIRECT / ORGANIC', 7 referred)
SELECT c.customer_id,
       c.full_name AS customer_name,
       c.city AS customer_city,
       COALESCE(r.full_name, 'DIRECT / ORGANIC') AS referred_by_name,
       COALESCE(r.city, 'N/A') AS referrer_city
FROM bank_customers c
LEFT JOIN bank_customers r
       ON c.referred_by = r.customer_id
ORDER BY c.customer_id ASC;

-- Q7: Ledger Clearing Reference Completeness (COUNT(*) vs COUNT(col) + Conditional Aggregation)
-- Business Question: Audit total transactions, count with external reference codes, count missing
--                    reference codes, and split CREDIT vs DEBIT transaction counts.
-- Expected Row Count: 1 summary row (20 total, 16 with ref, 4 missing ref, 9 CREDIT, 11 DEBIT)
SELECT COUNT(*) AS total_transactions,
       COUNT(reference_code) AS txns_with_reference,
       COUNT(*) - COUNT(reference_code) AS txns_missing_reference,
       SUM(CASE WHEN txn_type = 'CREDIT' THEN 1 ELSE 0 END) AS credit_count,
       SUM(CASE WHEN txn_type = 'DEBIT'  THEN 1 ELSE 0 END) AS debit_count
FROM account_transactions;

-- Q8: Unified Compliance & AML Watchlist (UNION Set Operation)
-- Business Question: Combine non-VERIFIED KYC customers and FROZEN account holders into a
--                    unified compliance queue with explicit flag reasons.
-- Expected Row Count: 3 (CUST-007 FROZEN_ACCOUNT, CUST-010 KYC_PENDING, CUST-011 KYC_REJECTED)
SELECT c.customer_id,
       c.full_name,
       c.city,
       CASE WHEN c.kyc_status = 'PENDING' THEN 'KYC_PENDING' ELSE 'KYC_REJECTED' END AS flag_reason
FROM bank_customers c
WHERE c.kyc_status IN ('PENDING', 'REJECTED')
UNION
SELECT c.customer_id,
       c.full_name,
       c.city,
       'FROZEN_ACCOUNT' AS flag_reason
FROM bank_customers c
INNER JOIN bank_accounts a
        ON c.customer_id = a.customer_id
WHERE a.status = 'FROZEN'
ORDER BY customer_id ASC;

-- Q9: Highest-Balance ACTIVE Account per Account Type (Window Function RANK())
-- Business Question: Find the #1 highest-balance ACTIVE account in each account type segment.
-- Expected Row Count: 4 (CURRENT: ACC-1005, FD: ACC-1006, SALARY: ACC-1004, SAVINGS: ACC-1001)
WITH ranked_accounts AS (
    SELECT a.account_type,
           a.account_number,
           c.customer_id,
           c.full_name,
           a.balance,
           RANK() OVER (
               PARTITION BY a.account_type
               ORDER BY a.balance DESC, a.account_number ASC
           ) AS bal_rank
    FROM bank_accounts a
    INNER JOIN bank_customers c
            ON a.customer_id = c.customer_id
    WHERE a.status = 'ACTIVE'
)
SELECT account_type,
       account_number,
       customer_id,
       full_name,
       balance
FROM ranked_accounts
WHERE bal_rank = 1
ORDER BY balance DESC, account_type ASC;

-- Q10: Zero-Transaction ACTIVE Accounts (Dormancy Risk Outreach)
-- Business Question: Detect all ACTIVE accounts that have recorded zero ledger transactions.
-- Expected Row Count: 3 (ACC-1006 FD, ACC-1009 FD, ACC-1013 SAVINGS)
SELECT a.account_number,
       c.customer_id,
       c.full_name,
       a.account_type,
       a.balance,
       a.opened_date
FROM bank_accounts a
INNER JOIN bank_customers c
        ON a.customer_id = c.customer_id
LEFT JOIN account_transactions t
       ON a.account_number = t.account_number
WHERE a.status = 'ACTIVE'
  AND t.transaction_id IS NULL
ORDER BY a.balance DESC, a.account_number ASC;
