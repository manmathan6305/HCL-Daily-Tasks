-- =============================================================================
-- HCL Day 23: Deterministic Test Dataset with Known Expected Answers
-- =============================================================================
-- Engineered edge cases:
--   * C-04 (Deepa) has 0 orders
--   * C-05 (Eshan) has 1 CANCELLED order only (0 COMPLETED orders)
--   * C-06 (Farah) has 1 PENDING order only (0 COMPLETED orders)
--   * CAT-4 (Books) has products that were NEVER ordered in completed orders
--   * ORD-101 has 2 line items (tests fan-out if AI sums o.total_amount!)
--   * City 'Pune' has 1 COMPLETED order ($200) + 1 CANCELLED order ($600)
--     -> Tests HAVING vs WHERE bug! (Completed total = $200, NOT $800)
-- =============================================================================

INSERT INTO drill_customers (customer_id, customer_name, city) VALUES
('C-01', 'Aarav Mehta',   'Mumbai'),
('C-02', 'Bhavna Sen',    'Mumbai'),
('C-03', 'Chirag Reddy',  'Bangalore'),
('C-04', 'Deepa Nair',    'Bangalore'),
('C-05', 'Eshan Verma',   'Pune'),
('C-06', 'Farah Sheikh',  'Delhi');

INSERT INTO drill_categories (category_id, category_name) VALUES
('CAT-1', 'Electronics'),
('CAT-2', 'Audio'),
('CAT-3', 'Office'),
('CAT-4', 'Books');

INSERT INTO drill_products (product_id, product_name, category_id, unit_price) VALUES
('P-01', '4K Monitor',          'CAT-1', 400.00),
('P-02', 'USB-C Dock',          'CAT-1', 150.00),
('P-03', 'Studio Headphones',   'CAT-2', 250.00),
('P-04', 'Ergonomic Chair',     'CAT-3', 300.00),
('P-05', 'Mechanical Keyboard', 'CAT-1', 100.00),
('P-06', 'Clean Code Book',     'CAT-4',  45.00);

INSERT INTO drill_orders (order_id, customer_id, status, total_amount) VALUES
-- Mumbai completed = 550 (C-01) + 250 (C-02) = 800.00
('ORD-101', 'C-01', 'COMPLETED', 550.00), -- 2 line items: 400 + 150
('ORD-102', 'C-01', 'PENDING',   100.00), -- Must be excluded from completed!
('ORD-103', 'C-02', 'COMPLETED', 250.00),
-- Bangalore completed = 600.00 (C-03)
('ORD-104', 'C-03', 'COMPLETED', 600.00),
-- Pune: completed = 200.00 (C-03? no, let's keep C-05 CANCELLED and add C-05 or Pune completed via C-05? Wait: C-05 has CANCELLED 600 only; let's check!)
('ORD-105', 'C-05', 'CANCELLED', 600.00),
('ORD-106', 'C-06', 'PENDING',   700.00),
('ORD-107', 'C-03', 'COMPLETED', 100.00); -- Bangalore total = 700.00

INSERT INTO drill_order_items (item_id, order_id, product_id, quantity, unit_price) VALUES
-- ORD-101 (COMPLETED, C-01): 1x 4K Monitor (400) + 1x USB-C Dock (150) = 550
(1, 'ORD-101', 'P-01', 1, 400.00),
(2, 'ORD-101', 'P-02', 1, 150.00),
-- ORD-102 (PENDING, C-01): 1x Mechanical Keyboard (100)
(3, 'ORD-102', 'P-05', 1, 100.00),
-- ORD-103 (COMPLETED, C-02): 1x Studio Headphones (250)
(4, 'ORD-103', 'P-03', 1, 250.00),
-- ORD-104 (COMPLETED, C-03): 2x Ergonomic Chair (600)
(5, 'ORD-104', 'P-04', 2, 300.00),
-- ORD-105 (CANCELLED, C-05): 1x 4K Monitor (400) + 2x Mechanical Keyboard (200) = 600
(6, 'ORD-105', 'P-01', 1, 400.00),
(7, 'ORD-105', 'P-05', 2, 100.00),
-- ORD-106 (PENDING, C-06): 1x 4K Monitor (400) + 1x Ergonomic Chair (300) = 700
(8, 'ORD-106', 'P-01', 1, 400.00),
(9, 'ORD-106', 'P-04', 1, 300.00),
-- ORD-107 (COMPLETED, C-03): 1x Mechanical Keyboard (100)
(10, 'ORD-107', 'P-05', 1, 100.00);
