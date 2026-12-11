-- =============================================================================
-- HCL Day 23: Hands-On SQL Drill Schema (Deterministic E-Commerce Dataset)
-- =============================================================================

DROP TABLE IF EXISTS drill_order_items;
DROP TABLE IF EXISTS drill_orders;
DROP TABLE IF EXISTS drill_products;
DROP TABLE IF EXISTS drill_categories;
DROP TABLE IF EXISTS drill_customers;

CREATE TABLE drill_customers (
    customer_id   VARCHAR(10) PRIMARY KEY,
    customer_name VARCHAR(80) NOT NULL,
    city          VARCHAR(50) NOT NULL
);

CREATE TABLE drill_categories (
    category_id   VARCHAR(10) PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL
);

CREATE TABLE drill_products (
    product_id   VARCHAR(10) PRIMARY KEY,
    product_name VARCHAR(80) NOT NULL,
    category_id  VARCHAR(10) NOT NULL REFERENCES drill_categories(category_id),
    unit_price   DECIMAL(10, 2) NOT NULL
);

CREATE TABLE drill_orders (
    order_id     VARCHAR(10) PRIMARY KEY,
    customer_id  VARCHAR(10) NOT NULL REFERENCES drill_customers(customer_id),
    status       VARCHAR(20) NOT NULL, -- COMPLETED, PENDING, CANCELLED
    total_amount DECIMAL(10, 2) NOT NULL
);

CREATE TABLE drill_order_items (
    item_id    INTEGER PRIMARY KEY,
    order_id   VARCHAR(10) NOT NULL REFERENCES drill_orders(order_id),
    product_id VARCHAR(10) NOT NULL REFERENCES drill_products(product_id),
    quantity   INTEGER NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL
);
