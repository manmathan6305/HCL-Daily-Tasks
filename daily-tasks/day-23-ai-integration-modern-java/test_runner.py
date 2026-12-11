import os
import sqlite3


def split_sql_statements(sql_text: str) -> list[str]:
    """Strip SQL line comments first, then split into executable statements."""
    non_comment_lines = [
        line for line in sql_text.splitlines()
        if line.strip() and not line.strip().startswith("--")
    ]
    cleaned_script = "\n".join(non_comment_lines)
    return [stmt.strip() for stmt in cleaned_script.split(";") if stmt.strip()]


def verify_hands_on_drill_sql(base_dir: str) -> None:
    print(">> [PART A] Hands-On Drill: 3 E-Commerce SQL Reports (Buggy AI vs Corrected)")
    conn = sqlite3.connect(":memory:")
    cursor = conn.cursor()
    sql_dir = os.path.join(base_dir, "sql")

    with open(os.path.join(sql_dir, "drill-schema.sql"), "r", encoding="utf-8") as f:
        cursor.executescript(f.read())
    with open(os.path.join(sql_dir, "drill-seed.sql"), "r", encoding="utf-8") as f:
        cursor.executescript(f.read())

    # 1. Prove Buggy AI Queries Fail Expected Row Counts / Totals
    buggy_r1 = """
        SELECT c.customer_id, c.customer_name, COUNT(o.order_id), COALESCE(SUM(o.total_amount), 0)
        FROM drill_customers c
        LEFT JOIN drill_orders o ON c.customer_id = o.customer_id
        WHERE o.status = 'COMPLETED'
        GROUP BY c.customer_id, c.customer_name
    """
    buggy_r1_rows = cursor.execute(buggy_r1).fetchall()
    assert len(buggy_r1_rows) == 3, f"Expected buggy R1 to drop to 3 rows, got {len(buggy_r1_rows)}"
    print(f"  [R1 BUG REPRODUCED] LEFT JOIN + WHERE o.status='COMPLETED' dropped 3 customers -> {len(buggy_r1_rows)} rows (Expected: 6)")

    buggy_r2 = """
        SELECT cat.category_id, cat.category_name, p.product_name,
               SUM(oi.quantity) AS total_units,
               SUM(o.total_amount) AS revenue
        FROM drill_categories cat
        INNER JOIN drill_products p ON cat.category_id = p.category_id
        INNER JOIN drill_order_items oi ON p.product_id = oi.product_id
        INNER JOIN drill_orders o ON oi.order_id = o.order_id
        WHERE o.status = 'COMPLETED'
        GROUP BY cat.category_id
        ORDER BY revenue DESC
    """
    buggy_r2_rows = cursor.execute(buggy_r2).fetchall()
    elec_buggy_rev = [r[4] for r in buggy_r2_rows if r[0] == "CAT-1"][0]
    assert elec_buggy_rev == 1200.0, f"Expected buggy R2 fan-out Electronics=1200.0, got {elec_buggy_rev}"
    print(f"  [R2 BUG REPRODUCED] Missing GROUP BY cols + order-level SUM fan-out inflated Electronics to ${elec_buggy_rev:.2f} (Expected: $650.00)")

    buggy_r3 = """
        SELECT c.city, COUNT(o.order_id) AS order_count, SUM(o.total_amount) AS city_revenue
        FROM drill_customers c
        INNER JOIN drill_orders o ON c.customer_id = o.customer_id
        GROUP BY c.city
        HAVING o.status = 'COMPLETED' AND SUM(o.total_amount) > 500.00
        ORDER BY city_revenue DESC
    """
    buggy_r3_rows = cursor.execute(buggy_r3).fetchall()
    mumbai_buggy = [r for r in buggy_r3_rows if r[0] == "Mumbai"][0]
    assert mumbai_buggy[2] == 900.0, f"Expected buggy R3 HAVING leak Mumbai=900.0, got {mumbai_buggy[2]}"
    print(f"  [R3 BUG REPRODUCED] HAVING o.status='COMPLETED' leaked PENDING order -> Mumbai=${mumbai_buggy[2]:.2f} across {mumbai_buggy[1]} orders (Expected: $800.00 / 2 orders)")

    # 2. Execute and Assert Corrected SQL Queries from drill-reports.sql
    with open(os.path.join(sql_dir, "drill-reports.sql"), "r", encoding="utf-8") as f:
        fixed_queries = split_sql_statements(f.read())
    assert len(fixed_queries) == 3, f"Expected 3 queries in drill-reports.sql, found {len(fixed_queries)}"

    r1_rows = cursor.execute(fixed_queries[0]).fetchall()
    expected_r1 = [
        ("C-01", "Aarav Mehta", 1, 550.0),
        ("C-02", "Bhavna Sen", 1, 250.0),
        ("C-03", "Chirag Reddy", 2, 700.0),
        ("C-04", "Deepa Nair", 0, 0.0),
        ("C-05", "Eshan Verma", 0, 0.0),
        ("C-06", "Farah Sheikh", 0, 0.0),
    ]
    assert r1_rows == expected_r1, f"Corrected R1 mismatch:\nExpected: {expected_r1}\nActual:   {r1_rows}"
    print(f"  [R1 FIXED PASS] Row count = {len(r1_rows)}/6 | All zero-completed customers preserved accurately")

    r2_rows = cursor.execute(fixed_queries[1]).fetchall()
    expected_r2 = [
        ("CAT-1", "Electronics", 3, 650.0),
        ("CAT-3", "Office", 2, 600.0),
        ("CAT-2", "Audio", 1, 250.0),
    ]
    assert r2_rows == expected_r2, f"Corrected R2 mismatch:\nExpected: {expected_r2}\nActual:   {r2_rows}"
    print(f"  [R2 FIXED PASS] Row count = {len(r2_rows)}/3 | Electronics=$650.00, Office=$600.00, Audio=$250.00")

    r3_rows = cursor.execute(fixed_queries[2]).fetchall()
    expected_r3 = [
        ("Mumbai", 2, 800.0),
        ("Bangalore", 2, 700.0),
    ]
    assert r3_rows == expected_r3, f"Corrected R3 mismatch:\nExpected: {expected_r3}\nActual:   {r3_rows}"
    print(f"  [R3 FIXED PASS] Row count = {len(r3_rows)}/2 | Mumbai=$800.00 (2 orders), Bangalore=$700.00 (2 orders)")

    conn.close()


def verify_project_banking_sql(base_dir: str) -> None:
    print("\n>> [PART B] Smart Banking Project: 3 SQL Reports (Edge Seed + Full 20-Row Compatibility)")
    conn = sqlite3.connect(":memory:")
    cursor = conn.cursor()

    sql_dir = os.path.join(base_dir, "sql")
    proj_schema = os.path.join(base_dir, "..", "day-21-views-indexing-constraints", "sql", "project-constraints.sql")
    with open(proj_schema, "r", encoding="utf-8") as f:
        cursor.executescript(f.read())
    with open(os.path.join(sql_dir, "project-verify-seed.sql"), "r", encoding="utf-8") as f:
        cursor.executescript(f.read())

    # 1. Reproduce 3 Buggy Project AI SQL Outputs
    buggy_p1 = """
        SELECT c.customer_id, c.full_name, c.city, COUNT(a.account_number), SUM(a.balance)
        FROM bank_customers c
        INNER JOIN bank_accounts a ON c.customer_id = a.customer_id
        WHERE c.kyc_status = 'VERIFIED' AND a.status = 'ACTIVE'
        GROUP BY c.customer_id, c.full_name, c.city
    """
    buggy_p1_rows = cursor.execute(buggy_p1).fetchall()
    assert len(buggy_p1_rows) == 3, f"Expected buggy P1 to drop CUST-B03 -> 3 rows, got {len(buggy_p1_rows)}"
    print(f"  [PROJECT SQL 1 BUG REPRODUCED] INNER JOIN dropped 0-account customer CUST-B03 -> {len(buggy_p1_rows)} rows (Expected: 4)")

    buggy_p2 = """
        SELECT c.customer_id, c.full_name, c.city,
               SUM(a.balance) AS active_balance,
               SUM(CASE WHEN t.txn_type = 'DEBIT' THEN t.amount ELSE 0 END) AS debit_vol
        FROM bank_customers c
        INNER JOIN bank_accounts a ON c.customer_id = a.customer_id AND a.status = 'ACTIVE'
        LEFT JOIN account_transactions t ON a.account_number = t.account_number
        GROUP BY c.customer_id
        ORDER BY active_balance DESC
    """
    buggy_p2_rows = cursor.execute(buggy_p2).fetchall()
    b01_inflated = [r[3] for r in buggy_p2_rows if r[0] == "CUST-B01"][0]
    assert b01_inflated == 140000.0, f"Expected buggy P2 join fan-out CUST-B01=140000.0, got {b01_inflated}"
    print(f"  [PROJECT SQL 2 BUG REPRODUCED] 1:N join fan-out + missing GROUP BY cols inflated CUST-B01 balance to ${b01_inflated:,.2f} (Expected: $100,000.00)")

    buggy_p3 = """
        SELECT c.city, COUNT(t.transaction_id) AS txn_cnt, SUM(t.amount) AS vol
        FROM bank_customers c
        INNER JOIN bank_accounts a ON c.customer_id = a.customer_id
        INNER JOIN account_transactions t ON a.account_number = t.account_number
        GROUP BY c.city
        HAVING t.txn_type = 'DEBIT' AND SUM(t.amount) > 30000.00
        ORDER BY vol DESC
    """
    buggy_p3_rows = cursor.execute(buggy_p3).fetchall()
    assert len(buggy_p3_rows) == 0, f"Expected buggy P3 HAVING error to nondeterministically drop cities (0 rows), got {len(buggy_p3_rows)}"
    print(f"  [PROJECT SQL 3 BUG REPRODUCED] HAVING t.txn_type='DEBIT' evaluated arbitrary CREDIT row -> {len(buggy_p3_rows)} rows (Expected: 2 cities)")

    # 2. Execute and Assert Corrected Project SQL from project-reports-verified.sql
    with open(os.path.join(sql_dir, "project-reports-verified.sql"), "r", encoding="utf-8") as f:
        proj_queries = split_sql_statements(f.read())
    assert len(proj_queries) == 3, f"Expected 3 queries in project-reports-verified.sql, found {len(proj_queries)}"

    p1_rows = cursor.execute(proj_queries[0]).fetchall()
    expected_p1 = [
        ("CUST-B01", "Aarav Mehta", "Mumbai", 2, 100000.0),
        ("CUST-B02", "Bhavna Sen", "Delhi", 1, 30000.0),
        ("CUST-B03", "Chirag Reddy", "Mumbai", 0, 0.0),
        ("CUST-B04", "Deepa Rao", "Bangalore", 1, 55000.0),
    ]
    assert p1_rows == expected_p1, f"Project SQL 1 mismatch:\nExpected: {expected_p1}\nActual:   {p1_rows}"
    print(f"  [PROJECT SQL 1 FIXED PASS] Row count = {len(p1_rows)}/4 | CUST-B03 preserved with 0 active / $0.00")

    p2_rows = cursor.execute(proj_queries[1]).fetchall()
    expected_p2 = [
        ("CUST-B01", "Aarav Mehta", "Mumbai", 100000.0, 37000.0),
        ("CUST-B04", "Deepa Rao", "Bangalore", 55000.0, 35000.0),
        ("CUST-B02", "Bhavna Sen", "Delhi", 30000.0, 12000.0),
    ]
    assert p2_rows == expected_p2, f"Project SQL 2 mismatch:\nExpected: {expected_p2}\nActual:   {p2_rows}"
    print(f"  [PROJECT SQL 2 FIXED PASS] Row count = {len(p2_rows)}/3 | Zero join fan-out; CUST-B01=$100,000 balance / $37,000 debit")

    p3_rows = cursor.execute(proj_queries[2]).fetchall()
    expected_p3 = [
        ("Mumbai", 2, 37000.0),
        ("Bangalore", 1, 35000.0),
    ]
    assert p3_rows == expected_p3, f"Project SQL 3 mismatch:\nExpected: {expected_p3}\nActual:   {p3_rows}"
    print(f"  [PROJECT SQL 3 FIXED PASS] Row count = {len(p3_rows)}/2 | Mumbai=$37,000.00, Bangalore=$35,000.00")
    conn.close()

    # 3. Also verify project-reports-verified.sql against Day 19 20-row seed
    conn_full = sqlite3.connect(":memory:")
    cur_full = conn_full.cursor()
    day19_schema = os.path.join(base_dir, "..", "day-19-crud-operations", "sql", "project-schema.sql")
    day19_seed = os.path.join(base_dir, "..", "day-19-crud-operations", "sql", "project-seed.sql")
    with open(day19_schema, "r", encoding="utf-8") as f:
        cur_full.executescript(f.read())
    with open(day19_seed, "r", encoding="utf-8") as f:
        cur_full.executescript(f.read())

    full_p1 = cur_full.execute(proj_queries[0]).fetchall()
    full_p2 = cur_full.execute(proj_queries[1]).fetchall()
    full_p3 = cur_full.execute(proj_queries[2]).fetchall()
    assert len(full_p1) == 20, f"Expected 20 customers in Day 19 seed, got {len(full_p1)}"
    assert len(full_p2) == 20, f"Expected 20 customers in Day 19 seed, got {len(full_p2)}"
    assert len(full_p3) == 1 and full_p3[0] == ("Delhi", 1, 50000.0), f"Unexpected Day 19 P3 result: {full_p3}"
    conn_full.close()
    print("  [DAY 19 20-ROW COMPATIBILITY PASS] P1=20 rows, P2=20 rows, P3=[('Delhi', 1, 50000.0)]")


if __name__ == "__main__":
    print("==========================================================================")
    print("  HCL Day 23: AI SQL Audit & Deterministic Row-Count Verification         ")
    print("==========================================================================")
    current_dir = os.path.dirname(os.path.abspath(__file__))
    verify_hands_on_drill_sql(current_dir)
    verify_project_banking_sql(current_dir)
    print("\n>> ALL SQL CHECKS PASSED: Every AI output verified against known results!")
