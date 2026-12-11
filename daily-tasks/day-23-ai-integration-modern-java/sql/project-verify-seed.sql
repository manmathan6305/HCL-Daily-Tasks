-- =============================================================================
-- HCL Day 23: Smart Banking Project Verification Seed (Edge-Case Dataset)
-- Assumes Day 21 project-constraints.sql schema:
--   bank_customers, bank_accounts, account_transactions
-- Engineered edge cases:
--   * CUST-B01 (Aarav, Mumbai, VERIFIED): 2 ACTIVE accounts (SAVINGS 40k + CURRENT 60k), 3 txns
--   * CUST-B02 (Bhavna, Delhi, VERIFIED): 1 ACTIVE account (30k) + 1 DORMANT account (20k), 2 txns
--   * CUST-B03 (Chirag, Mumbai, VERIFIED): 0 accounts (newly KYC-verified customer)
--   * CUST-B04 (Deepa, Bangalore, VERIFIED): 1 ACTIVE SALARY account (55k), 2 txns (1 CREDIT, 1 DEBIT)
--   * CUST-B05 (Eshan, Delhi, PENDING): 1 FROZEN account (15k) (must be excluded from VERIFIED/ACTIVE)
-- =============================================================================

INSERT INTO bank_customers (customer_id, full_name, email, phone, kyc_status, city) VALUES
('CUST-B01', 'Aarav Mehta',   'aarav.b@smartbank.in',   '+91-90001', 'VERIFIED', 'Mumbai'),
('CUST-B02', 'Bhavna Sen',    'bhavna.b@smartbank.in',  '+91-90002', 'VERIFIED', 'Delhi'),
('CUST-B03', 'Chirag Reddy',  'chirag.b@smartbank.in',  '+91-90003', 'VERIFIED', 'Mumbai'),
('CUST-B04', 'Deepa Rao',     'deepa.b@smartbank.in',   '+91-90004', 'VERIFIED', 'Bangalore'),
('CUST-B05', 'Eshan Nair',    'eshan.b@smartbank.in',   '+91-90005', 'PENDING',  'Delhi');

INSERT INTO bank_accounts (account_number, customer_id, account_type, balance, status, opened_date) VALUES
('ACC-B101', 'CUST-B01', 'SAVINGS', 40000.00, 'ACTIVE',  '2025-01-10'),
('ACC-B102', 'CUST-B01', 'CURRENT', 60000.00, 'ACTIVE',  '2025-02-15'),
('ACC-B201', 'CUST-B02', 'SAVINGS', 30000.00, 'ACTIVE',  '2025-03-01'),
('ACC-B202', 'CUST-B02', 'CURRENT', 20000.00, 'DORMANT', '2025-03-05'),
('ACC-B401', 'CUST-B04', 'SALARY',  55000.00, 'ACTIVE',  '2025-04-12'),
('ACC-B501', 'CUST-B05', 'SAVINGS', 15000.00, 'FROZEN',  '2025-05-01');

INSERT INTO account_transactions (transaction_id, account_number, txn_type, amount, balance_after, description) VALUES
('TXN-B01', 'ACC-B101', 'CREDIT', 10000.00, 40000.00, 'Salary credit'),
('TXN-B02', 'ACC-B101', 'DEBIT',  15000.00, 25000.00, 'Rent NEFT'),
('TXN-B03', 'ACC-B102', 'DEBIT',  22000.00, 60000.00, 'Vendor settlement'),
-- Mumbai DEBIT total = 15000 + 22000 = 37000.00 (> 30000)
('TXN-B04', 'ACC-B201', 'CREDIT', 40000.00, 30000.00, 'Bonus deposit'),
('TXN-B05', 'ACC-B201', 'DEBIT',  12000.00, 18000.00, 'Utility bill'),
-- Delhi DEBIT total = 12000.00 (even with CREDIT 40k, total all-type = 52k; DEBIT ONLY = 12k <= 30k!)
('TXN-B06', 'ACC-B401', 'CREDIT', 55000.00, 55000.00, 'Payroll credit'),
('TXN-B07', 'ACC-B401', 'DEBIT',  35000.00, 20000.00, 'Laptop EMI payoff');
-- Bangalore DEBIT total = 35000.00 (> 30000)
