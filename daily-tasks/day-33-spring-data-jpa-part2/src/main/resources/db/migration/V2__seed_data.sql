-- =============================================================================
-- Flyway Migration V2: Deterministic Seed Dataset for Day 33
-- =============================================================================

INSERT INTO authors (name, country, email) VALUES
('Joshua Bloch',   'USA',   'jbloch@author.local'),
('A. Narayanan',   'India', 'narayanan@author.local'),
('R. Kulkarni',    'India', 'kulkarni@author.local'),
('Martin Kleppmann', 'UK',  'kleppmann@author.local');

INSERT INTO categories (name) VALUES
('Java'),
('Spring'),
('Databases'),
('Distributed Systems');

INSERT INTO books (author_id, isbn, title, total_copies, available_copies, version) VALUES
(1, '978-0134685991', 'Effective Java',                    6, 4, 0),
(1, '978-0321336781', 'Java Puzzlers',                     4, 2, 0),
(2, '978-0000000019', 'Java Platform Handbook',            5, 3, 0),
(3, '978-0000000026', 'Spring Architecture Notes',         4, 2, 0),
(4, '978-1449373320', 'Designing Data-Intensive Apps',     3, 1, 0);

INSERT INTO book_categories (book_id, category_id) VALUES
(1, 1),
(2, 1),
(3, 1),
(3, 2),
(4, 2),
(5, 3),
(5, 4);

INSERT INTO branches (branch_code, branch_name, city, ifsc_code, region) VALUES
('BR001', 'Mumbai Nariman Point',  'Mumbai',    'SMBK0001001', 'WEST'),
('BR002', 'Bangalore Indiranagar', 'Bangalore', 'SMBK0002001', 'SOUTH'),
('BR003', 'New Delhi Connaught',   'Delhi',     'SMBK0003001', 'NORTH');

INSERT INTO bank_customers (customer_id, full_name, email, phone, kyc_status, city, referred_by) VALUES
('CUST001', 'Ananya Rao',  'ananya.rao@hclbank.local',  '+91-910001', 'VERIFIED', 'Mumbai',    NULL),
('CUST002', 'Rohit Mehta', 'rohit.mehta@hclbank.local', '+91-910002', 'VERIFIED', 'Mumbai',    'CUST001'),
('CUST004', 'Kavya Nair',  'kavya.nair@hclbank.local',  '+91-910004', 'VERIFIED', 'Bangalore', NULL),
('CUST009', 'Priya Iyer',  'priya.iyer@hclbank.local',  '+91-910009', 'VERIFIED', 'Delhi',     'CUST001');

INSERT INTO bank_accounts (account_number, customer_id, branch_code, account_type, balance, status, opened_date, owner_email, version) VALUES
('ACC10001', 'CUST001', 'BR001', 'SAVINGS', 125000.00, 'ACTIVE',  '2024-03-15', 'ananya.rao@hclbank.local', 0),
('ACC10002', 'CUST002', 'BR001', 'CURRENT', 450000.00, 'ACTIVE',  '2024-06-01', 'rohit.mehta@hclbank.local', 0),
('ACC10003', 'CUST001', 'BR002', 'SALARY',   82000.50, 'ACTIVE',  '2025-01-10', 'ananya.rao@hclbank.local', 0),
('ACC10004', 'CUST004', 'BR003', 'SAVINGS',      0.00, 'DORMANT', '2023-11-20', 'kavya.nair@hclbank.local', 0);

INSERT INTO account_transactions (transaction_id, account_number, txn_type, channel, amount, balance_after, txn_timestamp, reference_code, description) VALUES
('TXN5001', 'ACC10001', 'CREDIT', 'NEFT', 25000.00, 125000.00, '2026-12-10 09:15:00', 'NEFT-5001', 'Monthly salary credit'),
('TXN5002', 'ACC10002', 'DEBIT',  'IMPS', 15000.00, 450000.00, '2026-12-11 14:30:00', 'IMPS-5002', 'Vendor invoice payout');
