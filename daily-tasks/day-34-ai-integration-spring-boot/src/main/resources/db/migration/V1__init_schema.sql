-- =============================================================================
-- Flyway Migration V1: Day 34 Library Members (Lab) & Smart Banking Loans (Module 2)
-- =============================================================================

CREATE TABLE library_members (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_code    VARCHAR(20)  NOT NULL UNIQUE,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    tier           VARCHAR(20)  NOT NULL,
    status         VARCHAR(20)  NOT NULL,
    internal_notes VARCHAR(255),
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_member_tier CHECK (tier IN ('STUDENT', 'FACULTY', 'PUBLIC')),
    CONSTRAINT chk_member_status CHECK (status IN ('ACTIVE', 'SUSPENDED'))
);

CREATE TABLE bank_customers (
    customer_id VARCHAR(15)  PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(120) NOT NULL UNIQUE,
    kyc_status  VARCHAR(20)  NOT NULL
);

CREATE TABLE bank_accounts (
    account_number VARCHAR(20)    PRIMARY KEY,
    customer_id    VARCHAR(15)    NOT NULL,
    balance        DECIMAL(15, 2) NOT NULL,
    status         VARCHAR(20)    NOT NULL,
    version        BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT fk_ba_cust FOREIGN KEY (customer_id) REFERENCES bank_customers(customer_id)
);

CREATE TABLE loan_applications (
    loan_id               VARCHAR(20)    PRIMARY KEY,
    customer_id           VARCHAR(15)    NOT NULL,
    disbursement_account  VARCHAR(20)    NOT NULL,
    loan_type             VARCHAR(20)    NOT NULL,
    principal_amount      DECIMAL(15, 2) NOT NULL,
    interest_rate         DECIMAL(5, 2)  NOT NULL,
    tenure_months         INT            NOT NULL,
    status                VARCHAR(20)    NOT NULL,
    version               BIGINT         NOT NULL DEFAULT 0,
    created_at            TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_loan_cust FOREIGN KEY (customer_id) REFERENCES bank_customers(customer_id),
    CONSTRAINT fk_loan_acc FOREIGN KEY (disbursement_account) REFERENCES bank_accounts(account_number),
    CONSTRAINT chk_loan_amount CHECK (principal_amount >= 1000.00),
    CONSTRAINT chk_loan_tenure CHECK (tenure_months BETWEEN 6 AND 360),
    CONSTRAINT chk_loan_status CHECK (status IN ('PENDING', 'APPROVED', 'DISBURSED', 'REJECTED'))
);
