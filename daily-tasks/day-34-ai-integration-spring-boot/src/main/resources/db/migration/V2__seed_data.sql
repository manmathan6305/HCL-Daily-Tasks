INSERT INTO library_members (member_code, full_name, email, tier, status, internal_notes) VALUES
('MEM101', 'Ananya Deshmukh', 'ananya.d@library.local', 'FACULTY', 'ACTIVE', 'Internal faculty clearance #F-09'),
('MEM102', 'Rohan Kulkarni',  'rohan.k@library.local',  'STUDENT', 'ACTIVE', 'Verified student ID #S-44'),
('MEM103', 'Neha Nair',       'neha.n@library.local',   'PUBLIC',  'ACTIVE', 'Deposit paid');

INSERT INTO bank_customers (customer_id, full_name, email, kyc_status) VALUES
('CUST001', 'Ananya Rao',  'ananya.rao@hclbank.local',  'VERIFIED'),
('CUST002', 'Rohit Mehta', 'rohit.mehta@hclbank.local', 'VERIFIED'),
('CUST004', 'Kavya Nair',  'kavya.nair@hclbank.local',  'PENDING');

INSERT INTO bank_accounts (account_number, customer_id, balance, status, version) VALUES
('ACC10001', 'CUST001', 125000.00, 'ACTIVE', 0),
('ACC10002', 'CUST002', 450000.00, 'ACTIVE', 0),
('ACC10004', 'CUST004',      0.00, 'DORMANT', 0);

INSERT INTO loan_applications (loan_id, customer_id, disbursement_account, loan_type, principal_amount, interest_rate, tenure_months, status, version) VALUES
('LN2001', 'CUST001', 'ACC10001', 'PERSONAL', 100000.00, 10.50, 24, 'PENDING', 0),
('LN2002', 'CUST002', 'ACC10002', 'BUSINESS', 350000.00,  9.25, 36, 'APPROVED', 0);
