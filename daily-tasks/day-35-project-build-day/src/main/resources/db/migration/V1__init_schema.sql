-- =============================================================================
-- Flyway Migration V1: Smart Banking Service 1 (3NF Schema + @Version)
-- =============================================================================

CREATE TABLE branches (
    branch_code VARCHAR(10) PRIMARY KEY,
    branch_name VARCHAR(80) NOT NULL,
    city        VARCHAR(50) NOT NULL,
    ifsc_code   VARCHAR(15) NOT NULL UNIQUE,
    region      VARCHAR(20) NOT NULL,
    CONSTRAINT chk_branch_region CHECK (region IN ('NORTH', 'SOUTH', 'EAST', 'WEST'))
);

CREATE TABLE bank_customers (
    customer_id VARCHAR(15)  PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    phone       VARCHAR(20)  NOT NULL,
    kyc_status  VARCHAR(20)  NOT NULL DEFAULT 'VERIFIED',
    city        VARCHAR(50)  NOT NULL,
    referred_by VARCHAR(15),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cust_referrer FOREIGN KEY (referred_by) REFERENCES bank_customers(customer_id) ON DELETE SET NULL,
    CONSTRAINT chk_cust_kyc CHECK (kyc_status IN ('PENDING', 'VERIFIED', 'REJECTED'))
);

CREATE TABLE bank_accounts (
    account_number VARCHAR(20)    PRIMARY KEY,
    customer_id    VARCHAR(15)    NOT NULL,
    branch_code    VARCHAR(10)    NOT NULL,
    account_type   VARCHAR(20)    NOT NULL,
    balance        DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    status         VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    opened_date    DATE           NOT NULL,
    owner_email    VARCHAR(120)   NOT NULL,
    version        BIGINT         NOT NULL DEFAULT 0,
    updated_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_acc_cust FOREIGN KEY (customer_id) REFERENCES bank_customers(customer_id) ON DELETE RESTRICT,
    CONSTRAINT fk_acc_branch FOREIGN KEY (branch_code) REFERENCES branches(branch_code) ON DELETE RESTRICT,
    CONSTRAINT chk_acc_balance CHECK (balance >= 0.00),
    CONSTRAINT chk_acc_type CHECK (account_type IN ('SAVINGS', 'CURRENT', 'SALARY', 'FD')),
    CONSTRAINT chk_acc_status CHECK (status IN ('ACTIVE', 'DORMANT', 'FROZEN', 'CLOSED'))
);

CREATE TABLE account_transactions (
    transaction_id VARCHAR(25)    PRIMARY KEY,
    account_number VARCHAR(20)    NOT NULL,
    txn_type       VARCHAR(10)    NOT NULL,
    channel        VARCHAR(15)    NOT NULL,
    amount         DECIMAL(12, 2) NOT NULL,
    balance_after  DECIMAL(15, 2) NOT NULL,
    txn_timestamp  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reference_code VARCHAR(30),
    description    VARCHAR(200)   NOT NULL,
    CONSTRAINT fk_txn_acc FOREIGN KEY (account_number) REFERENCES bank_accounts(account_number) ON DELETE CASCADE,
    CONSTRAINT chk_txn_type CHECK (txn_type IN ('CREDIT', 'DEBIT')),
    CONSTRAINT chk_txn_channel CHECK (channel IN ('ATM', 'UPI', 'NEFT', 'IMPS', 'BRANCH', 'TRANSFER', 'CARD', 'CASH')),
    CONSTRAINT chk_txn_amount CHECK (amount > 0.00),
    CONSTRAINT chk_txn_bal_after CHECK (balance_after >= 0.00)
);

CREATE INDEX idx_acc_customer_status ON bank_accounts(customer_id, status);
CREATE INDEX idx_txn_account_time ON account_transactions(account_number, txn_timestamp DESC);
