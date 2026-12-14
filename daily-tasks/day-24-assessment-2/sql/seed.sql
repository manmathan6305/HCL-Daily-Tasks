-- =============================================================================
-- HCL Day 24: ASSESSMENT 2 — Final Project Seed Dataset
-- Deterministic dataset engineered to verify all 10 trainer business questions,
-- edge cases (zero-account customers, zero-account branches, zero-txn accounts,
-- NULL reference codes, self-referential referrals, FROZEN/DORMANT/PENDING flags).
-- =============================================================================

-- 1. Branches (6 branches; BR-GOA intentionally has 0 active accounts)
INSERT INTO branches (branch_code, branch_name, city, ifsc_code, region) VALUES
('BR-MUM1', 'Mumbai Nariman Point',  'Mumbai',    'SMBK0001001', 'WEST'),
('BR-BLR1', 'Bangalore Indiranagar', 'Bangalore', 'SMBK0002001', 'SOUTH'),
('BR-DEL1', 'New Delhi Connaught',   'Delhi',     'SMBK0003001', 'NORTH'),
('BR-HYD1', 'Hyderabad Hitech City', 'Hyderabad', 'SMBK0004001', 'SOUTH'),
('BR-KOL1', 'Kolkata Park Street',   'Kolkata',   'SMBK0005001', 'EAST'),
('BR-GOA1', 'Panaji Miramar Desk',   'Panaji',    'SMBK0006001', 'WEST');

-- 2. Customers (12 customers; includes organic, referred, VERIFIED 0-account, PENDING, REJECTED)
INSERT INTO bank_customers (customer_id, full_name, email, phone, kyc_status, city, referred_by) VALUES
('CUST-001', 'Aarav Mehta',    'aarav.m@smartbank.in',   '+91-910001', 'VERIFIED', 'Mumbai',    NULL),
('CUST-002', 'Bhavna Sen',     'bhavna.s@smartbank.in',  '+91-910002', 'VERIFIED', 'Kolkata',   'CUST-001'),
('CUST-003', 'Chirag Reddy',   'chirag.r@smartbank.in',  '+91-910003', 'VERIFIED', 'Hyderabad', 'CUST-001'),
('CUST-004', 'Deepika Rao',    'deepika.r@smartbank.in', '+91-910004', 'VERIFIED', 'Bangalore', NULL),
('CUST-005', 'Eshan Nair',     'eshan.n@smartbank.in',   '+91-910005', 'VERIFIED', 'Bangalore', 'CUST-004'),
('CUST-006', 'Farah Sheikh',   'farah.s@smartbank.in',   '+91-910006', 'VERIFIED', 'Delhi',     NULL),
('CUST-007', 'Gaurav Jain',    'gaurav.j@smartbank.in',  '+91-910007', 'VERIFIED', 'Mumbai',    'CUST-001'),
('CUST-008', 'Harini Iyer',    'harini.i@smartbank.in',  '+91-910008', 'VERIFIED', 'Hyderabad', 'CUST-003'),
('CUST-009', 'Inderjeet Kaur', 'inder.k@smartbank.in',   '+91-910009', 'VERIFIED', 'Delhi',     NULL),
('CUST-010', 'Jaya Bhatt',     'jaya.b@smartbank.in',    '+91-910010', 'PENDING',  'Mumbai',    'CUST-007'),
('CUST-011', 'Karan Kulkarni', 'karan.k@smartbank.in',   '+91-910011', 'REJECTED', 'Bangalore', NULL),
('CUST-012', 'Leela Das',      'leela.d@smartbank.in',   '+91-910012', 'VERIFIED', 'Kolkata',   'CUST-002');
-- Note: CUST-009 has 0 accounts; CUST-008 has ONLY a DORMANT account (0 ACTIVE accounts).

-- 3. Bank Accounts (15 accounts across ACTIVE, DORMANT, FROZEN, CLOSED)
INSERT INTO bank_accounts (account_number, customer_id, branch_code, account_type, balance, status, opened_date) VALUES
('ACC-1001', 'CUST-001', 'BR-MUM1', 'SAVINGS',  85000.00, 'ACTIVE',  '2024-01-10'),
('ACC-1002', 'CUST-001', 'BR-MUM1', 'CURRENT', 145000.00, 'ACTIVE',  '2024-02-14'),
('ACC-1003', 'CUST-002', 'BR-KOL1', 'SAVINGS',  62000.00, 'ACTIVE',  '2024-03-01'),
('ACC-1004', 'CUST-003', 'BR-HYD1', 'SALARY',   92000.00, 'ACTIVE',  '2024-03-18'),
('ACC-1005', 'CUST-004', 'BR-BLR1', 'CURRENT', 210000.00, 'ACTIVE',  '2024-04-05'),
('ACC-1006', 'CUST-004', 'BR-BLR1', 'FD',      150000.00, 'ACTIVE',  '2024-04-20'),
('ACC-1007', 'CUST-005', 'BR-BLR1', 'SALARY',   78000.00, 'ACTIVE',  '2024-05-12'),
('ACC-1008', 'CUST-006', 'BR-DEL1', 'SAVINGS',  54000.00, 'ACTIVE',  '2024-06-01'),
('ACC-1009', 'CUST-006', 'BR-DEL1', 'FD',      120000.00, 'ACTIVE',  '2024-06-15'),
('ACC-1010', 'CUST-007', 'BR-MUM1', 'SAVINGS',  38000.00, 'ACTIVE',  '2024-07-08'),
('ACC-1011', 'CUST-007', 'BR-MUM1', 'CURRENT',  45000.00, 'FROZEN',  '2024-07-19'),
('ACC-1012', 'CUST-008', 'BR-HYD1', 'SAVINGS',  24000.00, 'DORMANT', '2024-08-03'),
('ACC-1013', 'CUST-010', 'BR-MUM1', 'SAVINGS',  19000.00, 'ACTIVE',  '2024-09-11'),
('ACC-1014', 'CUST-011', 'BR-BLR1', 'SAVINGS',   5000.00, 'CLOSED',  '2024-09-25'),
('ACC-1015', 'CUST-012', 'BR-KOL1', 'SALARY',   67000.00, 'ACTIVE',  '2024-10-02');
-- Active accounts with ZERO transactions: ACC-1006 (FD), ACC-1009 (FD), ACC-1013 (PENDING KYC)

-- 4. Account Transactions (20 ledger entries; some CASH/internal entries have NULL reference_code)
INSERT INTO account_transactions (transaction_id, account_number, txn_type, channel, amount, balance_after, txn_timestamp, reference_code, description) VALUES
('TXN-001', 'ACC-1001', 'CREDIT', 'NEFT',  50000.00,  85000.00, '2026-11-01 09:30:00', 'NEFT-8801', 'Salary & bonus credit'),
('TXN-002', 'ACC-1001', 'DEBIT',  'UPI',    8500.00,  76500.00, '2026-11-02 11:15:00', 'UPI-4410',  'Apartment maintenance'),
('TXN-003', 'ACC-1002', 'CREDIT', 'IMPS',  90000.00, 145000.00, '2026-11-03 14:20:00', 'IMPS-9910', 'Client milestone invoice'),
('TXN-004', 'ACC-1002', 'DEBIT',  'NEFT',  42000.00, 103000.00, '2026-11-04 16:45:00', 'NEFT-8802', 'Cloud infrastructure vendor'),
('TXN-005', 'ACC-1003', 'CREDIT', 'UPI',   18000.00,  62000.00, '2026-11-05 10:00:00', 'UPI-4411',  'Freelance retainer'),
('TXN-006', 'ACC-1003', 'DEBIT',  'CARD',   6500.00,  55500.00, '2026-11-06 19:20:00', 'POS-7701',  'Electronics retail purchase'),
('TXN-007', 'ACC-1004', 'CREDIT', 'NEFT',  92000.00,  92000.00, '2026-11-07 09:00:00', 'NEFT-8803', 'Monthly payroll credit'),
('TXN-008', 'ACC-1004', 'DEBIT',  'UPI',   14000.00,  78000.00, '2026-11-08 13:10:00', 'UPI-4412',  'Rent transfer'),
('TXN-009', 'ACC-1005', 'CREDIT', 'NEFT', 160000.00, 210000.00, '2026-11-09 11:40:00', 'NEFT-8804', 'Enterprise settlement'),
('TXN-010', 'ACC-1005', 'DEBIT',  'IMPS',  38000.00, 172000.00, '2026-11-10 15:05:00', 'IMPS-9911', 'Supplier advance'),
('TXN-011', 'ACC-1005', 'DEBIT',  'CARD',  28000.00, 144000.00, '2026-11-11 18:30:00', 'POS-7702',  'Corporate travel booking'),
('TXN-012', 'ACC-1007', 'CREDIT', 'NEFT',  78000.00,  78000.00, '2026-11-12 09:10:00', 'NEFT-8805', 'Monthly payroll credit'),
('TXN-013', 'ACC-1007', 'DEBIT',  'UPI',   12000.00,  66000.00, '2026-11-13 20:15:00', 'UPI-4413',  'Family transfer'),
('TXN-014', 'ACC-1008', 'CREDIT', 'CASH',  15000.00,  54000.00, '2026-11-14 12:00:00', NULL,        'Branch counter cash deposit'),
('TXN-015', 'ACC-1008', 'DEBIT',  'CASH',   4000.00,  50000.00, '2026-11-15 12:30:00', NULL,        'ATM cash withdrawal'),
('TXN-016', 'ACC-1010', 'CREDIT', 'UPI',   12000.00,  38000.00, '2026-11-16 10:45:00', 'UPI-4414',  'Refund credit'),
('TXN-017', 'ACC-1010', 'DEBIT',  'CARD',   5500.00,  32500.00, '2026-11-17 17:50:00', 'POS-7703',  'Grocery & pharmacy'),
('TXN-018', 'ACC-1011', 'DEBIT',  'CASH',   2000.00,  45000.00, '2026-11-18 11:00:00', NULL,        'Pre-freeze branch fee'),
('TXN-019', 'ACC-1015', 'CREDIT', 'NEFT',  67000.00,  67000.00, '2026-11-19 09:05:00', 'NEFT-8806', 'Monthly payroll credit'),
('TXN-020', 'ACC-1015', 'DEBIT',  'IMPS',  16000.00,  51000.00, '2026-11-20 14:25:00', NULL,        'Instant transfer (no external ref)');
