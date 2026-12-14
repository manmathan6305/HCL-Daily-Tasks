import os
import sqlite3


def split_sql_statements(sql_text: str) -> list[str]:
    """Strip line comments before splitting on semicolons."""
    non_comment_lines = [
        line for line in sql_text.splitlines()
        if line.strip() and not line.strip().startswith("--")
    ]
    cleaned_script = "\n".join(non_comment_lines)
    return [stmt.strip() for stmt in cleaned_script.split(";") if stmt.strip()]


def verify_constraints_and_cascades(conn: sqlite3.Connection, cursor: sqlite3.Cursor) -> None:
    print("\n>> [RUBRIC 2A] Constraints & Referential Integrity Drill:")
    bad_statements = [
        ("Negative account balance (chk_acc_balance)",
         "INSERT INTO bank_accounts VALUES ('ACC-BAD1', 'CUST-001', 'BR-MUM1', 'SAVINGS', -100.00, 'ACTIVE', '2026-01-01')"),
        ("Zero transaction amount (chk_txn_amount)",
         "INSERT INTO account_transactions VALUES ('TXN-BAD1', 'ACC-1001', 'DEBIT', 'UPI', 0.00, 85000.00, '2026-12-01', NULL, 'Invalid zero')"),
        ("Invalid KYC status (chk_cust_kyc)",
         "INSERT INTO bank_customers VALUES ('CUST-BAD1', 'Bad KYC', 'badkyc@smartbank.in', '+91-000', 'VIP', 'Mumbai', NULL, CURRENT_TIMESTAMP)"),
        ("Malformed email (chk_cust_email)",
         "INSERT INTO bank_customers VALUES ('CUST-BAD2', 'Bad Email', 'invalid-email', '+91-000', 'VERIFIED', 'Mumbai', NULL, CURRENT_TIMESTAMP)"),
        ("Self-referral loop (chk_cust_no_self_ref)",
         "INSERT INTO bank_customers VALUES ('CUST-SELF', 'Loop User', 'loop@smartbank.in', '+91-000', 'VERIFIED', 'Mumbai', 'CUST-SELF', CURRENT_TIMESTAMP)"),
        ("Duplicate email (UNIQUE)",
         "INSERT INTO bank_customers VALUES ('CUST-DUP', 'Dup Email', 'aarav.m@smartbank.in', '+91-000', 'VERIFIED', 'Mumbai', NULL, CURRENT_TIMESTAMP)"),
        ("ON DELETE RESTRICT protecting customer with accounts",
         "DELETE FROM bank_customers WHERE customer_id = 'CUST-001'"),
    ]
    for label, sql in bad_statements:
        try:
            cursor.execute(sql)
            raise AssertionError(f"Constraint failed to reject: {label}")
        except sqlite3.IntegrityError as ex:
            print(f"  [REJECTED] {label} -> {ex}")

    # Verify ON DELETE CASCADE inside a savepoint so seed stays intact
    cursor.execute("SAVEPOINT sp_cascade_check")
    cursor.execute("INSERT INTO bank_accounts VALUES ('ACC-TMP', 'CUST-009', 'BR-DEL1', 'SAVINGS', 1000.00, 'ACTIVE', '2026-12-01')")
    cursor.execute("INSERT INTO account_transactions VALUES ('TXN-TMP', 'ACC-TMP', 'CREDIT', 'UPI', 1000.00, 1000.00, '2026-12-01', NULL, 'Temp seed')")
    cursor.execute("DELETE FROM bank_accounts WHERE account_number = 'ACC-TMP'")
    remaining = cursor.execute("SELECT COUNT(*) FROM account_transactions WHERE account_number = 'ACC-TMP'").fetchone()[0]
    assert remaining == 0, f"ON DELETE CASCADE failed: {remaining} child txns left"
    cursor.execute("ROLLBACK TO SAVEPOINT sp_cascade_check")
    cursor.execute("RELEASE SAVEPOINT sp_cascade_check")
    conn.commit()
    print("  [VERIFIED] ON DELETE CASCADE removed child ledger rows atomically")


def verify_indexes_and_views(cursor: sqlite3.Cursor) -> None:
    print("\n>> [RUBRIC 2B] EXPLAIN QUERY PLAN & Reporting Views Verification:")
    plan_txn = cursor.execute(
        "EXPLAIN QUERY PLAN SELECT transaction_id, amount FROM account_transactions "
        "WHERE account_number = 'ACC-1001' ORDER BY txn_timestamp DESC"
    ).fetchall()
    plan_txn_str = " | ".join(str(row) for row in plan_txn)
    assert "idx_txn_account_time" in plan_txn_str, f"Expected idx_txn_account_time in plan: {plan_txn_str}"
    print(f"  [EXPLAIN PASS] {plan_txn_str}")

    plan_cust = cursor.execute(
        "EXPLAIN QUERY PLAN SELECT customer_id, full_name FROM bank_customers "
        "WHERE city = 'Mumbai' AND kyc_status = 'VERIFIED'"
    ).fetchall()
    plan_cust_str = " | ".join(str(row) for row in plan_cust)
    assert "idx_cust_city_kyc" in plan_cust_str, f"Expected idx_cust_city_kyc in plan: {plan_cust_str}"
    print(f"  [EXPLAIN PASS] {plan_cust_str}")

    v1_rows = cursor.execute("SELECT * FROM v_customer_portfolio_summary").fetchall()
    assert len(v1_rows) == 10, f"Expected 10 VERIFIED rows in v_customer_portfolio_summary, got {len(v1_rows)}"
    v2_rows = cursor.execute("SELECT * FROM v_branch_liquidity_overview").fetchall()
    assert len(v2_rows) == 6, f"Expected 6 branch rows in v_branch_liquidity_overview, got {len(v2_rows)}"
    print(f"  [VIEWS PASS] v_customer_portfolio_summary={len(v1_rows)} rows, v_branch_liquidity_overview={len(v2_rows)} rows")


def verify_ten_queries(cursor: sqlite3.Cursor, sql_dir: str) -> None:
    print("\n>> [RUBRIC 3 & 4] Executing 10 Trainer-Given Business Queries (queries.sql):")
    with open(os.path.join(sql_dir, "queries.sql"), "r", encoding="utf-8") as f:
        queries = split_sql_statements(f.read())
    assert len(queries) == 10, f"Expected 10 queries in queries.sql, found {len(queries)}"

    results = [cursor.execute(q).fetchall() for q in queries]

    # Q1: VERIFIED customers with 0 ACTIVE accounts
    expected_q1 = [
        ("CUST-008", "Harini Iyer", "Hyderabad"),
        ("CUST-009", "Inderjeet Kaur", "Delhi"),
    ]
    assert results[0] == expected_q1, f"Q1 mismatch: {results[0]}"
    print(f"  [Q1 PASS] Zero-active-account VERIFIED customers = {len(results[0])} -> {[r[0] for r in results[0]]}")

    # Q2: High-net-worth portfolios > 100,000
    expected_q2 = [
        ("CUST-004", "Deepika Rao", "Bangalore", 2, 360000.0),
        ("CUST-001", "Aarav Mehta", "Mumbai", 2, 230000.0),
        ("CUST-006", "Farah Sheikh", "Delhi", 2, 174000.0),
    ]
    assert results[1] == expected_q2, f"Q2 mismatch: {results[1]}"
    print(f"  [Q2 PASS] Portfolios > $100k = {len(results[1])} -> {[(r[0], r[4]) for r in results[1]]}")

    # Q3: Branch deposit mobilization (all 6 branches)
    expected_q3 = [
        ("BR-BLR1", "Bangalore Indiranagar", "Bangalore", "SOUTH", 3, 438000.0),
        ("BR-MUM1", "Mumbai Nariman Point", "Mumbai", "WEST", 4, 287000.0),
        ("BR-DEL1", "New Delhi Connaught", "Delhi", "NORTH", 2, 174000.0),
        ("BR-KOL1", "Kolkata Park Street", "Kolkata", "EAST", 2, 129000.0),
        ("BR-HYD1", "Hyderabad Hitech City", "Hyderabad", "SOUTH", 1, 92000.0),
        ("BR-GOA1", "Panaji Miramar Desk", "Panaji", "WEST", 0, 0.0),
    ]
    assert results[2] == expected_q3, f"Q3 mismatch: {results[2]}"
    print(f"  [Q3 PASS] Branch liquidity rows = {len(results[2])} (BR-GOA1 preserved at $0.00)")

    # Q4: Fan-out-safe CTE balance vs net cashflow (9 active-account customers)
    assert len(results[3]) == 9, f"Expected 9 active-account customers in Q4, got {len(results[3])}"
    q4_by_id = {r[0]: r for r in results[3]}
    assert q4_by_id["CUST-004"] == ("CUST-004", "Deepika Rao", 360000.0, 160000.0, 66000.0, 94000.0), f"Q4 CUST-004 mismatch: {q4_by_id['CUST-004']}"
    assert q4_by_id["CUST-001"] == ("CUST-001", "Aarav Mehta", 230000.0, 140000.0, 50500.0, 89500.0), f"Q4 CUST-001 mismatch: {q4_by_id['CUST-001']}"
    print(f"  [Q4 PASS] CTE fan-out-safe rollup rows = {len(results[3])} | CUST-004 net=+$94,000, CUST-001 net=+$89,500")

    # Q5: High-throughput DEBIT channels (> 35,000)
    expected_q5 = [
        ("IMPS", 2, 16000.0, 27000.0, 38000.0, 54000.0),
        ("NEFT", 1, 42000.0, 42000.0, 42000.0, 42000.0),
        ("CARD", 3, 5500.0, 13333.33, 28000.0, 40000.0),
    ]
    assert results[4] == expected_q5, f"Q5 mismatch: {results[4]}"
    print(f"  [Q5 PASS] DEBIT channels > $35k = {len(results[4])} -> {[(r[0], r[5]) for r in results[4]]}")

    # Q6: Referral self-join (all 12 customers)
    assert len(results[5]) == 12, f"Expected 12 customers in Q6, got {len(results[5])}"
    organic_count = sum(1 for r in results[5] if r[3] == "DIRECT / ORGANIC")
    assert organic_count == 5, f"Expected 5 organic customers, got {organic_count}"
    print(f"  [Q6 PASS] Referral self-join rows = {len(results[5])} (5 organic, 7 referred)")

    # Q7: Reference code completeness & CREDIT/DEBIT split
    expected_q7 = [(20, 16, 4, 9, 11)]
    assert results[6] == expected_q7, f"Q7 mismatch: {results[6]}"
    print(f"  [Q7 PASS] Audit summary = total=20, with_ref=16, missing_ref=4, credit=9, debit=11")

    # Q8: Unified compliance watchlist (UNION)
    expected_q8 = [
        ("CUST-007", "Gaurav Jain", "Mumbai", "FROZEN_ACCOUNT"),
        ("CUST-010", "Jaya Bhatt", "Mumbai", "KYC_PENDING"),
        ("CUST-011", "Karan Kulkarni", "Bangalore", "KYC_REJECTED"),
    ]
    assert results[7] == expected_q8, f"Q8 mismatch: {results[7]}"
    print(f"  [Q8 PASS] Compliance UNION watchlist = {len(results[7])} -> {[(r[0], r[3]) for r in results[7]]}")

    # Q9: Top ACTIVE account per account type (RANK() window)
    expected_q9 = [
        ("CURRENT", "ACC-1005", "CUST-004", "Deepika Rao", 210000.0),
        ("FD", "ACC-1006", "CUST-004", "Deepika Rao", 150000.0),
        ("SALARY", "ACC-1004", "CUST-003", "Chirag Reddy", 92000.0),
        ("SAVINGS", "ACC-1001", "CUST-001", "Aarav Mehta", 85000.0),
    ]
    assert results[8] == expected_q9, f"Q9 mismatch: {results[8]}"
    print(f"  [Q9 PASS] Top ACTIVE account per type = {len(results[8])} -> {[(r[0], r[1], r[4]) for r in results[8]]}")

    # Q10: Zero-transaction ACTIVE accounts
    expected_q10 = [
        ("ACC-1006", "CUST-004", "Deepika Rao", "FD", 150000.0, "2024-04-20"),
        ("ACC-1009", "CUST-006", "Farah Sheikh", "FD", 120000.0, "2024-06-15"),
        ("ACC-1013", "CUST-010", "Jaya Bhatt", "SAVINGS", 19000.0, "2024-09-11"),
    ]
    assert results[9] == expected_q10, f"Q10 mismatch: {results[9]}"
    print(f"  [Q10 PASS] Zero-transaction ACTIVE accounts = {len(results[9])} -> {[r[0] for r in results[9]]}")


def verify_transactions_acid(conn: sqlite3.Connection, cursor: sqlite3.Cursor) -> None:
    print("\n>> [RUBRIC 5] ACID Transaction Verification (COMMIT, ROLLBACK & SAVEPOINT):")
    initial_total = cursor.execute("SELECT SUM(balance) FROM bank_accounts").fetchone()[0]
    assert initial_total == 1194000.0, f"Unexpected initial total: {initial_total}"
    if conn.in_transaction:
        conn.commit()

    # 1. Atomic Transfer with COMMIT (15,000 from ACC-1001 -> ACC-1003)
    cursor.execute("BEGIN TRANSACTION")
    cursor.execute("UPDATE bank_accounts SET balance = balance - 15000.00 WHERE account_number = 'ACC-1001'")
    cursor.execute("UPDATE bank_accounts SET balance = balance + 15000.00 WHERE account_number = 'ACC-1003'")
    cursor.execute(
        "INSERT INTO account_transactions VALUES "
        "('TXN-A2-01', 'ACC-1001', 'DEBIT', 'NEFT', 15000.00, 70000.00, '2026-12-14 09:00:00', 'NEFT-A201', 'Assessment atomic debit')"
    )
    cursor.execute(
        "INSERT INTO account_transactions VALUES "
        "('TXN-A2-02', 'ACC-1003', 'CREDIT', 'NEFT', 15000.00, 77000.00, '2026-12-14 09:00:00', 'NEFT-A201', 'Assessment atomic credit')"
    )
    conn.commit()

    post_commit_total = cursor.execute("SELECT SUM(balance) FROM bank_accounts").fetchone()[0]
    acc_1001 = cursor.execute("SELECT balance FROM bank_accounts WHERE account_number = 'ACC-1001'").fetchone()[0]
    acc_1003 = cursor.execute("SELECT balance FROM bank_accounts WHERE account_number = 'ACC-1003'").fetchone()[0]
    assert post_commit_total == initial_total and acc_1001 == 70000.0 and acc_1003 == 77000.0
    print(f"  [COMMIT PASS] ACC-1001=$70,000, ACC-1003=$77,000 | Total ledger preserved=${post_commit_total:,.2f}")

    # 2. Forced Overdraft Failure -> ROLLBACK
    txn_count_before = cursor.execute("SELECT COUNT(*) FROM account_transactions").fetchone()[0]
    try:
        cursor.execute("BEGIN TRANSACTION")
        cursor.execute("UPDATE bank_accounts SET balance = balance + 5000.00 WHERE account_number = 'ACC-1003'")
        cursor.execute("UPDATE bank_accounts SET balance = balance - 999999.00 WHERE account_number = 'ACC-1001'")
        conn.commit()
        raise AssertionError("Overdraft update should have triggered CHECK constraint failure!")
    except sqlite3.IntegrityError as ex:
        conn.rollback()
        print(f"  [ROLLBACK TRIGGERED] Overdraft rejected: {ex}")

    post_rollback_total = cursor.execute("SELECT SUM(balance) FROM bank_accounts").fetchone()[0]
    acc_1003_after = cursor.execute("SELECT balance FROM bank_accounts WHERE account_number = 'ACC-1003'").fetchone()[0]
    txn_count_after = cursor.execute("SELECT COUNT(*) FROM account_transactions").fetchone()[0]
    assert post_rollback_total == initial_total and acc_1003_after == 77000.0 and txn_count_after == txn_count_before
    print(f"  [ROLLBACK PASS] Partial credit to ACC-1003 reverted cleanly (${acc_1003_after:,.2f}); total=${post_rollback_total:,.2f}")

    # 3. SAVEPOINT Partial Recovery
    cursor.execute("BEGIN TRANSACTION")
    cursor.execute("UPDATE bank_accounts SET balance = balance - 2000.00 WHERE account_number = 'ACC-1001'")
    cursor.execute("SAVEPOINT sp_fee")
    cursor.execute("UPDATE bank_accounts SET balance = balance - 500.00 WHERE account_number = 'ACC-1001'")
    cursor.execute("ROLLBACK TO SAVEPOINT sp_fee")
    cursor.execute("RELEASE SAVEPOINT sp_fee")
    conn.commit()
    acc_1001_sp = cursor.execute("SELECT balance FROM bank_accounts WHERE account_number = 'ACC-1001'").fetchone()[0]
    assert acc_1001_sp == 68000.0
    print(f"  [SAVEPOINT PASS] Rolled back nested fee while preserving primary debit -> ACC-1001=${acc_1001_sp:,.2f}")


def main() -> None:
    print("==========================================================================")
    print("  HCL Day 24: ASSESSMENT 2 - SQL Checkpoint Verification Engine           ")
    print("==========================================================================")
    base_dir = os.path.dirname(os.path.abspath(__file__))
    sql_dir = os.path.join(base_dir, "sql")

    conn = sqlite3.connect(":memory:")
    cursor = conn.cursor()
    cursor.execute("PRAGMA foreign_keys = ON;")

    with open(os.path.join(sql_dir, "schema.sql"), "r", encoding="utf-8") as f:
        cursor.executescript(f.read())
    with open(os.path.join(sql_dir, "seed.sql"), "r", encoding="utf-8") as f:
        cursor.executescript(f.read())

    counts = {
        tbl: cursor.execute(f"SELECT COUNT(*) FROM {tbl}").fetchone()[0]
        for tbl in ("branches", "bank_customers", "bank_accounts", "account_transactions")
    }
    assert counts == {"branches": 6, "bank_customers": 12, "bank_accounts": 15, "account_transactions": 20}
    print(f">> [RUBRIC 1] 3NF Schema & Seed Loaded: {counts}")

    verify_constraints_and_cascades(conn, cursor)
    verify_indexes_and_views(cursor)
    verify_ten_queries(cursor, sql_dir)
    verify_transactions_acid(conn, cursor)

    conn.close()
    print("\n==========================================================================")
    print("  A2 SQL RUBRIC SCORE: 100 / 100 - ALL CHECKS PASSED!                     ")
    print("==========================================================================")


if __name__ == "__main__":
    main()
