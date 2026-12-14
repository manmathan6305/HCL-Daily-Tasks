# 📅 Day 24: ASSESSMENT 2 — SQL Checkpoint

**Status:** Completed  
**Score:** 100 / 100 (A2 SQL Rubric)  
**Week:** 4 | **Sprint:** 2 | **Module:** 5  
**Deliverables:** `schema.sql`, `seed.sql`, `queries.sql` + A2 Rubric Documentation  
**Git Commit:** `day-24: assessment-2`

---

## 📋 Assessment Overview
Assessment 2 synthesizes relational database engineering competencies across Days 18 through 23 (`normalisation`, `joins`, `aggregation`, `constraints`, `indexing/views`, and `transactions`) using the finalized 3NF **Smart Banking & Financial Ledger** schema (`branches`, `bank_customers`, `bank_accounts`, `account_transactions`) and 10 trainer-given business queries.

---

## 📊 A2 SQL Rubric Breakdown (100 / 100)

| Competency Area | Max Score | Awarded | Evidence |
| :--- | :---: | :---: | :--- |
| Schema Design & 3NF Normalisation | 20 | 20 | 4-table 3NF schema (`branches` extracted, self-referential referral FK) |
| Constraints, Views & Indexing | 20 | 20 | `CHECK`, `UNIQUE`, `RESTRICT`/`CASCADE` FKs, 3 composite indexes, 2 views |
| Joins, Self-Joins, Windows & Set Ops | 20 | 20 | `LEFT JOIN + IS NULL`, self-join, `UNION`, `RANK() OVER (...)` |
| Aggregations & Fan-Out Safety | 20 | 20 | Strict `GROUP BY`, `WHERE` vs `HAVING`, `COUNT(*)` vs `COUNT(col)`, CTE rollup |
| Transactions & Automated Verification | 20 | 20 | Atomic `COMMIT`, forced overdraft `ROLLBACK`, `SAVEPOINT`, clean `test_runner.py` |

---

## 🏗️ Architecture & Project Structure
```text
day-24-assessment-2/
├── deliverables/
│   ├── assessment-2-rubric.md         # 100/100 A2 SQL rubric evaluation matrix
│   └── query-verification-report.md   # Observed Q1-Q10 outputs, EXPLAIN & ACID proofs
├── notes/
│   ├── normalisation-3nf-audit.md     # 1NF/2NF/3NF proof & anomaly prevention
│   └── sql-checkpoint-revision-quiz.md# 8-question SQL revision reference
├── sql/
│   ├── queries.sql                    # 10 trainer-given business questions
│   ├── schema.sql                     # Final 3NF Smart Banking DDL, indexes & views
│   └── seed.sql                       # Deterministic dataset (6 branches, 12 cust, 15 acc, 20 txns)
├── src/
│   └── SqlAssessmentRunner.java       # Java 21 assessment verification driver
├── test_runner.py                     # Automated SQLite checkpoint suite
└── README.md
```

---

## ⚙️ Compilation & Verification
```bash
# Run Python SQL checkpoint verification suite
python test_runner.py

# Compile & run via Java 21 driver
javac -d bin src/SqlAssessmentRunner.java
java -cp bin SqlAssessmentRunner
```
