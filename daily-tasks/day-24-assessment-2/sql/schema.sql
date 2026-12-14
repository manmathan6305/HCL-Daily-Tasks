-- =============================================================================
-- HCL Day 24: ASSESSMENT 2 — Final Project Schema (Smart Banking & Financial Ledger)
-- Normalisation: 3NF (Branches separated from Accounts; atomic attributes; no transitive dependencies)
-- Includes: PKs, FKs (RESTRICT & CASCADE), Self-Referential FK, CHECKs, UNIQUEs,
--           3 Justified Indexes, and 2 Reporting Views.
-- =============================================================================

DROP VIEW IF EXISTS v_branch_liquidity_overview;
DROP VIEW IF EXISTS v_customer_portfolio_summary;

DROP TABLE IF EXISTS account_transactions;
DROP TABLE IF EXISTS bank_accounts;
DROP TABLE IF EXISTS bank_customers;
DROP TABLE IF EXISTS branches;

-- 1. Branches Table (3NF Extraction: removes branch_name, city, ifsc_code, region from accounts)
CREATE TABLE branches (
    branch_code VARCHAR(10) PRIMARY KEY,
    branch_name VARCHAR(80) NOT NULL,
    city        VARCHAR(50) NOT NULL,
    ifsc_code   VARCHAR(15) NOT NULL UNIQUE,
    region      VARCHAR(20) NOT NULL,
    CONSTRAINT chk_branch_region CHECK (region IN ('NORTH', 'SOUTH', 'EAST', 'WEST'))
);

-- 2. Customers Table (with self-referential referral FK)
CREATE TABLE bank_customers (
    customer_id VARCHAR(15) PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    phone       VARCHAR(20) NOT NULL,
    kyc_status  VARCHAR(20) NOT NULL DEFAULT 'VERIFIED',
    city        VARCHAR(50) NOT NULL,
    referred_by VARCHAR(15),
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cust_referrer FOREIGN KEY (referred_by)
        REFERENCES bank_customers(customer_id) ON DELETE SET NULL,
    CONSTRAINT chk_cust_kyc CHECK (kyc_status IN ('PENDING', 'VERIFIED', 'REJECTED')),
    CONSTRAINT chk_cust_email CHECK (email LIKE '%@%.%'),
    CONSTRAINT chk_cust_no_self_ref CHECK (referred_by IS NULL OR referred_by <> customer_id)
);

-- 3. Bank Accounts Table
CREATE TABLE bank_accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    customer_id    VARCHAR(15) NOT NULL,
    branch_code    VARCHAR(10) NOT NULL,
    account_type   VARCHAR(20) NOT NULL,
    balance        DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    status         VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    opened_date    DATE NOT NULL,
    CONSTRAINT fk_acc_cust FOREIGN KEY (customer_id)
        REFERENCES bank_customers(customer_id) ON DELETE RESTRICT,
    CONSTRAINT fk_acc_branch FOREIGN KEY (branch_code)
        REFERENCES branches(branch_code) ON DELETE RESTRICT,
    CONSTRAINT chk_acc_balance CHECK (balance >= 0.00),
    CONSTRAINT chk_acc_type CHECK (account_type IN ('SAVINGS', 'CURRENT', 'SALARY', 'FD')),
    CONSTRAINT chk_acc_status CHECK (status IN ('ACTIVE', 'DORMANT', 'FROZEN', 'CLOSED'))
);

-- 4. Account Transactions Table (Immutable Financial Ledger)
CREATE TABLE account_transactions (
    transaction_id VARCHAR(25) PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    txn_type       VARCHAR(10) NOT NULL,
    channel        VARCHAR(15) NOT NULL,
    amount         DECIMAL(12, 2) NOT NULL,
    balance_after  DECIMAL(15, 2) NOT NULL,
    txn_timestamp  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reference_code VARCHAR(30),
    description    VARCHAR(200) NOT NULL,
    CONSTRAINT fk_txn_acc FOREIGN KEY (account_number)
        REFERENCES bank_accounts(account_number) ON DELETE CASCADE,
    CONSTRAINT chk_txn_type CHECK (txn_type IN ('CREDIT', 'DEBIT')),
    CONSTRAINT chk_txn_channel CHECK (channel IN ('UPI', 'NEFT', 'IMPS', 'CARD', 'CASH')),
    CONSTRAINT chk_txn_amount CHECK (amount > 0.00),
    CONSTRAINT chk_txn_bal_after CHECK (balance_after >= 0.00)
);

-- =============================================================================
-- Justified Composite Indexes
-- =============================================================================
-- 1. Statement retrieval by account ordered newest-first
CREATE INDEX idx_txn_account_time ON account_transactions(account_number, txn_timestamp DESC);

-- 2. Customer portfolio lookup filtered by active status
CREATE INDEX idx_acc_customer_status ON bank_accounts(customer_id, status);

-- 3. Regional KYC/AML compliance screening
CREATE INDEX idx_cust_city_kyc ON bank_customers(city, kyc_status);

-- =============================================================================
-- Reporting & Security Views
-- =============================================================================
-- View 1: Non-PII Verified Customer Portfolio Summary (omits phone/email)
CREATE VIEW v_customer_portfolio_summary AS
SELECT c.customer_id,
       c.full_name,
       c.city,
       c.kyc_status,
       COUNT(a.account_number) AS active_accounts,
       COALESCE(SUM(a.balance), 0.00) AS total_active_balance
FROM bank_customers c
LEFT JOIN bank_accounts a
       ON c.customer_id = a.customer_id
      AND a.status = 'ACTIVE'
WHERE c.kyc_status = 'VERIFIED'
GROUP BY c.customer_id, c.full_name, c.city, c.kyc_status;

-- View 2: Branch Liquidity Overview (preserves zero-account branches)
CREATE VIEW v_branch_liquidity_overview AS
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
GROUP BY b.branch_code, b.branch_name, b.city, b.region;
