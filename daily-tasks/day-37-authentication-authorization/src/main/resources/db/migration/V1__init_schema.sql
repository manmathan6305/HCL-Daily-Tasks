CREATE TABLE app_users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(60)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    customer_id   VARCHAR(15),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE books (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn             VARCHAR(20)  NOT NULL UNIQUE,
    title            VARCHAR(120) NOT NULL,
    author           VARCHAR(80)  NOT NULL,
    available_copies INT          NOT NULL
);

CREATE TABLE bank_accounts (
    account_number VARCHAR(20)    PRIMARY KEY,
    customer_id    VARCHAR(15)    NOT NULL,
    branch_code    VARCHAR(10)    NOT NULL,
    account_type   VARCHAR(20)    NOT NULL,
    balance        DECIMAL(15, 2) NOT NULL,
    status         VARCHAR(20)    NOT NULL
);
