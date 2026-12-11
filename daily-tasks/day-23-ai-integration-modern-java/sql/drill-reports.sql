-- =============================================================================
-- HCL Day 23: Hands-On Drill - 3 Verified SQL Reports (Corrected Versions)
-- Every query has been audited for Join Type, GROUP BY completeness,
-- Join Fan-Out prevention, and WHERE vs HAVING placement.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Report 1: Customer Completed Order Summary (Include ALL 6 Customers)
-- Fixes AI Bug: Replaced INNER JOIN + WHERE o.status='COMPLETED' with
--               LEFT JOIN ... AND o.status = 'COMPLETED'
-- Expected Row Count: 6 rows (C-01..C-06; C-04, C-05, C-06 have 0 / 0.00)
-- -----------------------------------------------------------------------------
SELECT c.customer_id,
       c.customer_name,
       COUNT(o.order_id) AS completed_orders,
       COALESCE(SUM(o.total_amount), 0.00) AS total_spend
FROM drill_customers c
LEFT JOIN drill_orders o
       ON c.customer_id = o.customer_id
      AND o.status = 'COMPLETED'
GROUP BY c.customer_id, c.customer_name
ORDER BY c.customer_id ASC;

-- -----------------------------------------------------------------------------
-- Report 2: Category Revenue & Units Sold (Completed Orders Only)
-- Fixes AI Bug: Added missing GROUP BY column (cat.category_name), removed
--               un-grouped product_name, and replaced SUM(o.total_amount)
--               fan-out with line-item granularity SUM(oi.quantity * oi.unit_price).
-- Expected Row Count: 3 rows (Electronics: 650, Office: 600, Audio: 250)
-- -----------------------------------------------------------------------------
SELECT cat.category_id,
       cat.category_name,
       SUM(oi.quantity) AS total_units,
       SUM(oi.quantity * oi.unit_price) AS revenue
FROM drill_categories cat
INNER JOIN drill_products p ON cat.category_id = p.category_id
INNER JOIN drill_order_items oi ON p.product_id = oi.product_id
INNER JOIN drill_orders o ON oi.order_id = o.order_id
WHERE o.status = 'COMPLETED'
GROUP BY cat.category_id, cat.category_name
ORDER BY revenue DESC, cat.category_id ASC;

-- -----------------------------------------------------------------------------
-- Report 3: Cities with Completed Order Revenue > $500.00
-- Fixes AI Bug: Moved o.status = 'COMPLETED' from HAVING to WHERE so non-completed
--               orders are excluded BEFORE grouping and summing.
-- Expected Row Count: 2 rows (Mumbai: 800.00, Bangalore: 700.00)
-- -----------------------------------------------------------------------------
SELECT c.city,
       COUNT(o.order_id) AS completed_orders,
       SUM(o.total_amount) AS city_revenue
FROM drill_customers c
INNER JOIN drill_orders o ON c.customer_id = o.customer_id
WHERE o.status = 'COMPLETED'
GROUP BY c.city
HAVING SUM(o.total_amount) > 500.00
ORDER BY city_revenue DESC, c.city ASC;
