-- =============================================================================
-- HCL Day 23: Smart Banking Project - 3 Verified SQL Reports
-- Schema: bank_customers, bank_accounts, account_transactions
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Project Report 1: All VERIFIED Customers & Active Portfolio Summary
-- Fixes AI Bug: Changed INNER JOIN + WHERE a.status='ACTIVE' to
--               LEFT JOIN ... AND a.status = 'ACTIVE' so VERIFIED customers
--               with 0 active accounts (CUST-B03) are preserved with 0 / 0.00.
-- Expected Row Count (Edge Seed): 4 VERIFIED customers
-- -----------------------------------------------------------------------------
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

-- -----------------------------------------------------------------------------
-- Project Report 2: Customer Active Balance vs Debit Volume (Fan-Out Safe)
-- Fixes AI Bug: Avoids 1:N join multiplication of a.balance across transactions
--               by pre-aggregating DEBIT transactions in a CTE, and includes
--               all non-aggregated SELECT columns in GROUP BY.
-- Expected Row Count (Edge Seed): 3 customers with ACTIVE accounts
-- -----------------------------------------------------------------------------
WITH account_debits AS (
    SELECT account_number,
           SUM(amount) AS debit_volume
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

-- -----------------------------------------------------------------------------
-- Project Report 3: High-Throughput Debit Cities (Debit Volume > 30,000.00)
-- Fixes AI Bug: Moved t.txn_type = 'DEBIT' from HAVING into WHERE before
--               GROUP BY so CREDIT amounts are never mixed into city totals.
-- Expected Row Count (Edge Seed): 2 cities (Mumbai: 37000.00, Bangalore: 35000.00)
-- -----------------------------------------------------------------------------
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
